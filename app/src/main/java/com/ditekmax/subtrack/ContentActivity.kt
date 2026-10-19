package com.ditekmax.subtrack

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ditekmax.subtrack.ui.theme.LocalFrostedColors
import com.ditekmax.subtrack.ui.theme.SubTrackTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private enum class BillingPeriod(
    val labelRes: Int,
) {
    MONTHLY(R.string.period_month),
    YEARLY(R.string.period_year),
    EVERY_30_DAYS(R.string.period_30days),
}

private data class DemoSubscription(
    val id: Int,
    val nameRes: Int,
    val price: String,
    val period: BillingPeriod,
    val paymentDate: LocalDate,
    val iconRes: Int,
)

private val demoSubscriptions = listOf(
    DemoSubscription(
        1, R.string.sub_music, "399 ₽", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 5), R.drawable.img_service_music,
    ),
    DemoSubscription(
        2, R.string.sub_work_notes, "8 $", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 9), R.drawable.img_service_work,
    ),
    DemoSubscription(
        3, R.string.sub_cloud, "249 ₽", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 12), R.drawable.img_service_cloud,
    ),
    DemoSubscription(
        4, R.string.sub_tasks, "5 $", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 15), R.drawable.img_service_work,
    ),
    DemoSubscription(
        5, R.string.sub_video, "399 ₽", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 16), R.drawable.img_service_video,
    ),
    DemoSubscription(
        6, R.string.sub_sport, "1 490 ₽", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 18), R.drawable.img_service_video,
    ),
    DemoSubscription(
        7, R.string.sub_study, "990 ₽", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 10, 20), R.drawable.img_service_study,
    ),
    DemoSubscription(
        8, R.string.sub_vpn, "30 $", BillingPeriod.YEARLY,
        LocalDate.of(2026, 10, 22), R.drawable.img_service_work,
    ),
    DemoSubscription(
        9, R.string.sub_storage, "2 990 ₽", BillingPeriod.YEARLY,
        LocalDate.of(2026, 10, 26), R.drawable.img_service_cloud,
    ),
    DemoSubscription(
        10, R.string.sub_hosting, "6 $", BillingPeriod.EVERY_30_DAYS,
        LocalDate.of(2026, 10, 30), R.drawable.img_service_cloud,
    ),
    DemoSubscription(
        11, R.string.sub_mobile, "600 ₽", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 11, 1), R.drawable.img_service_work,
    ),
    DemoSubscription(
        12, R.string.sub_editor, "12 $", BillingPeriod.MONTHLY,
        LocalDate.of(2026, 11, 1), R.drawable.img_service_work,
    ),
)

class ContentActivity : LoggedActivity() {

    private var settingsOpening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val userName = intent.getStringExtra(EXTRA_NAME).orEmpty()
        val userEmail = intent.getStringExtra(EXTRA_EMAIL).orEmpty()

        setContent {
            SubTrackTheme {
                ScreenFrame { modifier ->
                    ContentScreen(
                        subscriptions = demoSubscriptions,
                        onSettingsClick = {
                            if (!settingsOpening) {
                                settingsOpening = true

                                val settingsIntent = Intent(
                                    this@ContentActivity,
                                    SettingsActivity::class.java,
                                )
                                settingsIntent.putExtra(
                                    SettingsActivity.EXTRA_NAME,
                                    userName,
                                )
                                settingsIntent.putExtra(
                                    SettingsActivity.EXTRA_EMAIL,
                                    userEmail,
                                )
                                startActivity(settingsIntent)
                            }
                        },
                        modifier = modifier,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        settingsOpening = false
    }

    companion object {
        const val EXTRA_NAME =
            "com.ditekmax.subtrack.extra.USER_NAME"
        const val EXTRA_EMAIL =
            "com.ditekmax.subtrack.extra.USER_EMAIL"
    }
}

@Composable
private fun ContentScreen(
    subscriptions: List<DemoSubscription>,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern("d MMM", locale)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 21.dp,
            top = 8.dp,
            end = 21.dp,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        item(key = "heading") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.my_subscriptions),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                IconButton(onClick = onSettingsClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_profile),
                        contentDescription = stringResource(
                            R.string.open_settings,
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (subscriptions.isEmpty()) {
            item(key = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 70.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_empty_home),
                        contentDescription = null,
                        modifier = Modifier.size(
                            width = 200.dp,
                            height = 167.dp,
                        ),
                    )

                    Text(
                        text = stringResource(R.string.empty_subscriptions),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(
                items = subscriptions,
                key = { it.id },
            ) { subscription ->
                SubscriptionCard(
                    subscription = subscription,
                    formattedDate = subscription.paymentDate.format(formatter),
                )
            }
        }
    }
}

@Composable
private fun SubscriptionCard(
    subscription: DemoSubscription,
    formattedDate: String,
) {
    val glass = LocalFrostedColors.current
    val shape = RoundedCornerShape(19.dp)

    val strongStyle = MaterialTheme.typography.titleSmall.copy(
        fontSize = 13.sp,
        lineHeight = 16.9.sp,
        fontWeight = FontWeight(750),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 77.dp)
            .dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = 18.dp,
                    color = glass.shadow,
                    offset = DpOffset(0.dp, 6.dp),
                ),
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .drawWithCache {
                val direction = Offset(0.5f, 0.8660254f)
                val halfLength = (
                        size.width * direction.x +
                                size.height * direction.y
                        ) / 2f
                val gradientCenter = Offset(
                    size.width / 2f,
                    size.height / 2f,
                )

                val brush = Brush.linearGradient(
                    0f to glass.sheen,
                    0.66f to glass.sheen.copy(alpha = 0f),
                    start = gradientCenter - direction * halfLength,
                    end = gradientCenter + direction * halfLength,
                )

                onDrawBehind {
                    drawRect(brush)
                }
            }
            .innerShadow(
                shape = shape,
                shadow = Shadow(
                    radius = 0.dp,
                    color = glass.highlight,
                    offset = DpOffset(0.dp, 1.dp),
                ),
            )
            .border(1.dp, glass.border, shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    glass.iconBackground,
                    RoundedCornerShape(12.dp),
                )
                .border(
                    1.dp,
                    glass.border,
                    RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(subscription.iconRes),
                contentDescription = null,
                modifier = Modifier.size(25.dp),
                tint = glass.iconInk,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(subscription.nameRes),
                style = strongStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = formattedDate,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 14.3.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(
            modifier = Modifier.widthIn(max = 99.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = subscription.price,
                style = strongStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = stringResource(subscription.period.labelRes),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(
    name = "Подписки — светлая тема",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    widthDp = 360,
    heightDp = 800,
)
@Preview(
    name = "Подписки — тёмная тема",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 360,
    heightDp = 800,
)
@Preview(
    name = "Подписки — крупный текст",
    fontScale = 1.3f,
    widthDp = 360,
    heightDp = 800,
)
@Composable
private fun ContentPreview() {
    SubTrackTheme {
        ScreenFrame { modifier ->
            ContentScreen(
                subscriptions = demoSubscriptions,
                onSettingsClick = {},
                modifier = modifier,
            )
        }
    }
}

@Preview(
    name = "Пустой список",
    widthDp = 360,
    heightDp = 800,
)
@Composable
private fun EmptyContentPreview() {
    SubTrackTheme {
        ScreenFrame { modifier ->
            ContentScreen(
                subscriptions = emptyList(),
                onSettingsClick = {},
                modifier = modifier,
            )
        }
    }
}