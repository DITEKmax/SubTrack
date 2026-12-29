package com.ditekmax.subtrack

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ditekmax.subtrack.model.BillingPeriod
import com.ditekmax.subtrack.model.Subscription
import com.ditekmax.subtrack.storage.SubscriptionDatabase
import com.ditekmax.subtrack.storage.SubscriptionExport
import com.ditekmax.subtrack.storage.SubscriptionRepository
import com.ditekmax.subtrack.ui.theme.LocalFrostedColors
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val BillingPeriod.labelRes: Int
    get() = when (this) {
        BillingPeriod.MONTHLY -> R.string.period_month
        BillingPeriod.YEARLY -> R.string.period_year
        BillingPeriod.EVERY_30_DAYS -> R.string.period_30days
    }

private fun Subscription.iconResource(): Int =
    when (icon.lowercase(Locale.ROOT)) {
        "music" -> R.drawable.img_service_music
        "work" -> R.drawable.img_service_work
        "cloud" -> R.drawable.img_service_cloud
        "video" -> R.drawable.img_service_video
        "study" -> R.drawable.img_service_study
        else -> R.drawable.img_service_work
    }

@Composable
fun ContentScreen(
    subscriptions: List<Subscription>,
    onSettingsClick: () -> Unit,
    isLoading: Boolean,
    errorRes: Int?,
    hasMore: Boolean,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern("d MMM", locale)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("content-screen"),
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

                IconButton(
                    modifier = Modifier.testTag("content-settings"),
                    onClick = onSettingsClick,
                ) {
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

        item(key = "refresh") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    modifier = Modifier.testTag("content-refresh"),
                    enabled = !isLoading,
                    onClick = onRefresh,
                ) {
                    Text(
                        text = stringResource(R.string.network_refresh),
                    )
                }
            }
        }

        if (
            subscriptions.isEmpty() &&
            !isLoading &&
            errorRes == null
        ) {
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
                        modifier = Modifier.testTag("content-empty"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        items(
            items = subscriptions,
            key = { it.id },
        ) { subscription ->
            val formattedDate = runCatching {
                LocalDate.parse(subscription.paymentDate).format(formatter)
            }.getOrDefault(subscription.paymentDate)

            SubscriptionCard(
                subscription = subscription,
                formattedDate = formattedDate,
            )
        }

        if (isLoading) {
            item(key = "loading") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.testTag("content-loading"),
                    )

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.network_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (errorRes != null) {
            item(key = "error") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (subscriptions.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                R.string.subscriptions_saved_data,
                            ),
                            modifier = Modifier.testTag("content-saved"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    Text(
                        text = stringResource(errorRes),
                        modifier = Modifier.testTag("content-error"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )

                    Button(
                        modifier = Modifier.testTag("content-retry"),
                        enabled = !isLoading,
                        onClick = onRetry,
                    ) {
                        Text(
                            text = stringResource(R.string.network_retry),
                        )
                    }
                }
            }
        }

        if (hasMore && !isLoading && errorRes == null) {
            item(key = "load-more") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Button(
                        modifier = Modifier.testTag("content-load-more"),
                        onClick = onLoadMore,
                    ) {
                        Text(
                            text = stringResource(R.string.network_load_more),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionCard(
    subscription: Subscription,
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
                        size.width * direction.x + size.height * direction.y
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
            .padding(12.dp)
            .testTag("subscription-${subscription.id}"),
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
                painter = painterResource(subscription.iconResource()),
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
                text = subscription.name,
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

@Composable
fun ContentFragment(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appContext = LocalContext.current.applicationContext

    val repository = remember(appContext) {
        SubscriptionRepository(
            SubscriptionDatabase.getInstance(appContext).subscriptionDao(),
        )
    }

    val subscriptions = repository.subscriptions.collectAsStateWithLifecycle(
        initialValue = emptyList(),
    ).value

    val nextOffset = remember {
        mutableStateOf<Int?>(0)
    }
    val isLoading = remember {
        mutableStateOf(false)
    }
    val isInitializing = remember {
        mutableStateOf(true)
    }
    val errorRes = remember {
        mutableStateOf<Int?>(null)
    }
    val retryOffset = remember {
        mutableStateOf<Int?>(null)
    }
    val scope = rememberCoroutineScope()

    val subscriptionExport = remember(appContext) {
        SubscriptionExport(appContext)
    }

    suspend fun loadPage(offset: Int) {
        if (isLoading.value) return

        isLoading.value = true
        errorRes.value = null
        retryOffset.value = offset

        try {
            val loadedNextOffset = repository.loadPage(offset)

            nextOffset.value = loadedNextOffset
            retryOffset.value = null

            if (loadedNextOffset == null) {
                try {
                    val snapshot = repository.subscriptions.first()
                    subscriptionExport.createIfMissing(snapshot)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    Log.e(
                        "SubTrackExport",
                        "Could not export subscriptions",
                        error,
                    )
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(
                "SubTrackNetwork",
                "Could not load subscriptions",
                error,
            )

            errorRes.value = if (error is IOException) {
                R.string.network_error
            } else {
                R.string.network_load_error
            }

            try {
                val cachedSubscriptions = repository.subscriptions.first()

                if (cachedSubscriptions.isEmpty()) {
                    val saved = subscriptionExport.readSavedSubscriptions()
                        .distinctBy { it.id }

                    if (saved.isNotEmpty()) {
                        repository.saveAll(saved)
                        nextOffset.value = saved.size
                    }
                }
            } catch (fallbackError: CancellationException) {
                throw fallbackError
            } catch (fallbackError: Exception) {
                Log.w(
                    "SubTrackExport",
                    "Could not restore saved subscriptions to Room",
                    fallbackError,
                )
            }
        } finally {
            isLoading.value = false
        }
    }

    LaunchedEffect(repository) {
        try {
            val cachedSubscriptions = repository.subscriptions.first()
            nextOffset.value = cachedSubscriptions.size

            if (cachedSubscriptions.isEmpty()) {
                loadPage(0)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(
                "SubTrackRoom",
                "Could not read subscriptions from Room",
                error,
            )

            retryOffset.value = 0
            errorRes.value = R.string.network_load_error
        } finally {
            isInitializing.value = false
        }
    }

    val busy = isInitializing.value || isLoading.value

    ContentScreen(
        subscriptions = subscriptions,
        onSettingsClick = onSettingsClick,
        isLoading = busy,
        errorRes = errorRes.value,
        hasMore = nextOffset.value != null,
        onRefresh = {
            scope.launch {
                loadPage(0)
            }
        },
        onLoadMore = {
            scope.launch {
                nextOffset.value?.let { offset ->
                    loadPage(offset)
                }
            }
        },
        onRetry = {
            scope.launch {
                retryOffset.value?.let { offset ->
                    loadPage(offset)
                }
            }
        },
        modifier = modifier,
    )
}

/*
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
    val previewSubscriptions = listOf(
        Subscription(
            1, "Музыка", "399 ₽", BillingPeriod.MONTHLY,
            "2026-11-05", "music",
        ),
        Subscription(
            2, "Рабочие заметки", "8 $", BillingPeriod.MONTHLY,
            "2026-11-09", "work",
        ),
        Subscription(
            3, "Облако", "249 ₽", BillingPeriod.MONTHLY,
            "2026-11-12", "cloud",
        ),
        Subscription(
            4, "Задачи", "5 $", BillingPeriod.MONTHLY,
            "2026-11-15", "work",
        ),
        Subscription(
            5, "Видео", "399 ₽", BillingPeriod.MONTHLY,
            "2026-11-16", "video",
        ),
    )

    SubTrackTheme {
        ScreenFrame { modifier ->
            ContentScreen(
                subscriptions = previewSubscriptions,
                onSettingsClick = {},
                isLoading = false,
                errorRes = null,
                hasMore = true,
                onRefresh = {},
                onLoadMore = {},
                onRetry = {},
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
                isLoading = false,
                errorRes = null,
                hasMore = false,
                onRefresh = {},
                onLoadMore = {},
                onRetry = {},
                modifier = modifier,
            )
        }
    }
}

*/