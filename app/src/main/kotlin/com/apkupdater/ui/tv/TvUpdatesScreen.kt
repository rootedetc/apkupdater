package com.apkupdater.ui.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apkupdater.R
import com.apkupdater.data.ui.AppUpdate
import com.apkupdater.data.ui.Source
import com.apkupdater.data.ui.UpdatesUiState
import com.apkupdater.viewmodel.UpdatesViewModel
import io.github.g00fy2.versioncompare.Version
import kotlinx.coroutines.delay


private data class AppUpdateGroup(
	val packageName: String,
	val best: AppUpdate,
	val options: List<AppUpdate>
) {
	val installing: AppUpdate? get() = options.firstOrNull { it.isInstalling }
}

private fun compareNewestFirst(a: AppUpdate, b: AppUpdate): Int {
	val versionCmp = runCatching {
		Version(b.version).compareTo(Version(a.version))
	}.getOrElse { 0 }
	if (versionCmp != 0) return versionCmp
	return b.versionCode.compareTo(a.versionCode)
}

private fun groupUpdatesByApp(updates: List<AppUpdate>): List<AppUpdateGroup> =
	updates
		.groupBy { it.packageName }
		.map { (packageName, items) ->
			val sorted = items.sortedWith(::compareNewestFirst)
			AppUpdateGroup(
				packageName = packageName,
				best = sorted.first(),
				options = sorted
			)
		}

/*
 * Updates at ten feet. One row per app, grouped across matched sources.
 * The primary button updates immediately from the newest-version source;
 * the menu button beside it opens a D-pad source picker (and skip action).
 */
@Composable
fun TvUpdatesScreen(viewModel: UpdatesViewModel) {
	val state by viewModel.state().collectAsStateWithLifecycle()
	val handler = LocalUriHandler.current
	var pickerPackage by remember { mutableStateOf<String?>(null) }

	val groups = remember(state) {
		(state as? UpdatesUiState.Success)?.updates?.let(::groupUpdatesByApp).orEmpty()
	}

	Column(Modifier.fillMaxSize()) {
		TvScreenHeader(
			title = stringResource(R.string.tab_updates),
			subtitle = UpdatesSubtitle(state, groups.size)
		) {
			TvPillButton(
				text = stringResource(R.string.tv_check_updates),
				onClick = { viewModel.refresh() },
				primary = true
			)
		}

		when (state) {
			is UpdatesUiState.Loading -> TvSkeletonList(4)
			is UpdatesUiState.Error -> TvErrorState(
				title = stringResource(R.string.tv_error_title),
				body = stringResource(R.string.tv_error_body),
				retryLabel = stringResource(R.string.tv_try_again),
				onRetry = { viewModel.refresh() }
			)
			is UpdatesUiState.Success -> if (groups.isEmpty()) {
				// The header keeps the single primary action; the empty state explains.
				TvEmptyState(
					title = stringResource(R.string.tv_up_to_date_title),
					body = stringResource(R.string.tv_up_to_date_body)
				)
			} else {
				TvRowList {
					items(groups, key = { group -> group.packageName }) { group ->
						val best = group.best
						val installing = group.installing
						UpdateRow(
							displayName = best.displayName(),
							oldVersion = best.oldVersion,
							version = best.version,
							packageName = best.packageName,
							source = best.source,
							sourceCount = group.options.size,
							whatsNew = best.whatsNewLine(),
							isInstalling = installing != null,
							progress = installing?.progress ?: 0L,
							total = installing?.total ?: 0L,
							onInstall = { viewModel.install(best, handler) },
							onOpenMenu = { pickerPackage = group.packageName }
						)
					}
				}
			}
		}
	}

	val activeGroup = pickerPackage?.let { pkg -> groups.firstOrNull { it.packageName == pkg } }
	if (activeGroup != null) {
		TvSourcePickerDialog(
			group = activeGroup,
			onSelect = { selected ->
				pickerPackage = null
				viewModel.install(selected, handler)
			},
			onSkip = {
				pickerPackage = null
				activeGroup.options.forEach { viewModel.ignoreVersion(it.id) }
			},
			onDismiss = { pickerPackage = null }
		)
	}
}

@Composable
private fun UpdatesSubtitle(state: UpdatesUiState, appCount: Int): String = when (state) {
	is UpdatesUiState.Loading -> stringResource(R.string.tv_updates_checking)
	// The error state below carries the title and the recovery action.
	is UpdatesUiState.Error -> ""
	is UpdatesUiState.Success -> when {
		appCount == 1 -> stringResource(R.string.tv_updates_one)
		appCount > 1 -> stringResource(R.string.tv_updates_ready, appCount)
		// Empty: the empty state below carries the message, no duplicate line here.
		else -> ""
	}
}

/*
 * Plain arguments keep the row cheap to recompose and make it obvious that
 * everything here fits on two short lines.
 */
@Composable
private fun UpdateRow(
	displayName: String,
	oldVersion: String,
	version: String,
	packageName: String,
	source: Source,
	sourceCount: Int,
	whatsNew: String,
	isInstalling: Boolean,
	progress: Long,
	total: Long,
	onInstall: () -> Unit,
	onOpenMenu: () -> Unit
) = TvActionRow {
	TvAppIcon(packageName)
	Spacer(Modifier.width(18.dp))
	Column(Modifier.weight(1f)) {
		Text(
			text = displayName,
			style = MaterialTheme.typography.titleLarge,
			color = MaterialTheme.colorScheme.onSurface,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis
		)
		Spacer(Modifier.height(2.dp))
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(12.dp)
		) {
			Text(
				text = "$oldVersion  →  $version",
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.primary,
				maxLines = 1
			)
			TvSourceTag(source)
			if (sourceCount > 1) {
				TvStatusPill(
					text = stringResource(R.string.tv_sources_matched, sourceCount),
					tone = TvTone.Accent
				)
			}
		}
		if (whatsNew.isNotBlank()) {
			Spacer(Modifier.height(2.dp))
			Text(
				text = whatsNew,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
	Spacer(Modifier.width(24.dp))
	if (isInstalling) {
		TvUpdating(progress, total)
	} else {
		Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
			TvPillButton(
				text = stringResource(R.string.tv_update),
				onClick = onInstall,
				primary = true
			)
			TvIconAction(
				icon = Icons.Filled.Menu,
				description = stringResource(R.string.tv_choose_source),
				onClick = onOpenMenu
			)
		}
	}
}

@Composable
private fun TvSourcePickerDialog(
	group: AppUpdateGroup,
	onSelect: (AppUpdate) -> Unit,
	onSkip: () -> Unit,
	onDismiss: () -> Unit
) {
	val firstOption = remember { FocusRequester() }
	LaunchedEffect(group.packageName) {
		delay(80)
		runCatching { firstOption.requestFocus() }
	}

	Dialog(onDismissRequest = onDismiss) {
		val colors = MaterialTheme.colorScheme
		Surface(
			shape = RoundedCornerShape(14.dp),
			color = colors.surface,
			contentColor = colors.onSurface,
			border = BorderStroke(1.dp, colors.outlineVariant)
		) {
			Column(
				modifier = Modifier.width(620.dp).padding(24.dp),
				verticalArrangement = Arrangement.spacedBy(12.dp)
			) {
				Row(verticalAlignment = Alignment.CenterVertically) {
					TvAppIcon(group.packageName, 44.dp)
					Spacer(Modifier.width(14.dp))
					Column(Modifier.weight(1f)) {
						Text(
							text = stringResource(R.string.tv_choose_source),
							style = MaterialTheme.typography.headlineSmall,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
						Text(
							text = stringResource(R.string.tv_choose_source_body, group.best.displayName()),
							style = MaterialTheme.typography.bodySmall,
							color = colors.onSurfaceVariant,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
					}
				}

				Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					group.options.forEachIndexed { index, option ->
						TvSourceOptionRow(
							option = option,
							isNewest = index == 0 && group.options.size > 1,
							onClick = { onSelect(option) },
							modifier = if (index == 0) Modifier.focusRequester(firstOption) else Modifier
						)
					}
				}

				Spacer(Modifier.height(4.dp))
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
				) {
					TvPillButton(
						text = stringResource(R.string.tv_skip_version),
						onClick = onSkip
					)
					TvPillButton(
						text = stringResource(R.string.tv_cancel),
						onClick = onDismiss
					)
				}
			}
		}
	}
}

@Composable
private fun TvSourceOptionRow(
	option: AppUpdate,
	isNewest: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	var focused by remember { mutableStateOf(false) }
	val colors = MaterialTheme.colorScheme
	val whatsNew = option.whatsNewLine()

	Surface(
		onClick = onClick,
		modifier = modifier
			.fillMaxWidth()
			.onFocusChanged { focused = it.isFocused },
		shape = RoundedCornerShape(10.dp),
		color = if (focused) colors.surfaceVariant else colors.background,
		contentColor = colors.onSurface,
		border = BorderStroke(
			if (focused) 2.dp else 1.dp,
			if (focused) colors.primary else colors.outlineVariant
		)
	) {
		Row(
			modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Column(Modifier.weight(1f)) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(10.dp)
				) {
					TvSourceTag(option.source)
					Text(
						text = "${option.oldVersion}  →  ${option.version}",
						style = MaterialTheme.typography.bodyMedium,
						color = colors.primary,
						maxLines = 1
					)
				}
				if (whatsNew.isNotBlank()) {
					Spacer(Modifier.height(4.dp))
					Text(
						text = whatsNew,
						style = MaterialTheme.typography.bodySmall,
						color = colors.onSurfaceVariant,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis
					)
				}
			}
			if (isNewest) {
				Spacer(Modifier.width(12.dp))
				TvStatusPill(stringResource(R.string.tv_newest), TvTone.Accent)
			}
		}
	}
}
