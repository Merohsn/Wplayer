package dev.wplayer.app.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.style.LibraryActionBadges
import dev.wplayer.app.BuildConfig
import dev.wplayer.app.R
import dev.wplayer.app.ui.common.BackTopAppBar
import dev.wplayer.app.ui.common.readableWidth

/** The version of the open-source player this app is built on. */
private const val WPLAYER_BASE_VERSION = "0.1.33"

/**
 * Settings > About: the app, who made it, the project it is built on, and the
 * open-source libraries it contains with their licenses (collected at build
 * time by AboutLibraries; see app/build.gradle.kts).
 */
@Composable
fun AboutScreen(onBack: (() -> Unit)?) {
    val libraries by produceLibraries(R.raw.aboutlibraries)
    Scaffold(
        topBar = { BackTopAppBar(stringResource(R.string.settings_about), onBack) },
    ) { padding ->
        LibrariesContainer(
            libraries = libraries,
            modifier = Modifier.readableWidth(),
            contentPadding = padding,
            actionLabels = LibraryActionBadges(
                source = stringResource(R.string.about_source),
                website = stringResource(R.string.about_website),
                viewLicense = stringResource(R.string.about_view_license),
            ),
            licenseDialogConfirmText = stringResource(R.string.action_ok),
            header = {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = BuildConfig.VERSION_NAME,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.about_developer)) },
                        supportingContent = { Text(stringResource(R.string.about_developer_name)) },
                    )
                }
                item {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.about_email)) },
                        supportingContent = { Text(stringResource(R.string.about_email_value)) },
                    )
                }
                item {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.about_handle)) },
                        supportingContent = { Text(stringResource(R.string.about_handle_value)) },
                    )
                }
                item {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.about_based_on)) },
                        supportingContent = { Text(stringResource(R.string.about_based_on_value, WPLAYER_BASE_VERSION)) },
                    )
                }
                item {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.about_version)) },
                        supportingContent = { Text(BuildConfig.VERSION_NAME) },
                    )
                }
                item {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.about_license)) },
                        supportingContent = { Text(stringResource(R.string.about_license_summary)) },
                    )
                }
                item { SectionHeader(R.string.about_open_source) }
            },
        )
    }
}
