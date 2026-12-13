package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object HisoraIcons {

    private inline fun vec(
        name: String,
        autoMirror: Boolean = false,
        block: PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }.build()

    val AccountBalance: ImageVector by lazy {
        vec("AccountBalance") {
            moveTo(4f, 10f); verticalLineToRelative(7f); horizontalLineToRelative(3f); verticalLineToRelative(-7f); close()
            moveTo(10.5f, 10f); verticalLineToRelative(7f); horizontalLineToRelative(3f); verticalLineToRelative(-7f); close()
            moveTo(2f, 22f); horizontalLineToRelative(19f); verticalLineToRelative(-3f); horizontalLineTo(2f); close()
            moveTo(17f, 10f); verticalLineToRelative(7f); horizontalLineToRelative(3f); verticalLineToRelative(-7f); close()
            moveTo(11.5f, 1f); lineTo(2f, 6f); verticalLineToRelative(2f); horizontalLineToRelative(19f); verticalLineTo(6f); close()
        }
    }

    val AccountBalanceWallet: ImageVector by lazy {
        vec("AccountBalanceWallet") {
            moveTo(21f, 18f); verticalLineToRelative(1f); curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f); horizontalLineTo(5f)
            curveToRelative(-1.11f, 0f, -2f, -0.9f, -2f, -2f); verticalLineTo(5f); curveToRelative(0f, -1.1f, 0.89f, -2f, 2f, -2f)
            horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f); verticalLineToRelative(1f); horizontalLineToRelative(-9f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(8f); curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(9f); close()
            moveTo(12f, 16f); horizontalLineToRelative(10f); verticalLineTo(8f); horizontalLineTo(12f); verticalLineToRelative(8f); close()
            moveTo(16f, 13.5f); curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveToRelative(0.67f, -1.5f, 1.5f, -1.5f); reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveToRelative(-0.67f, 1.5f, -1.5f, 1.5f); close()
        }
    }

    val Analytics: ImageVector by lazy {
        vec("Analytics") {
            moveTo(19f, 3f); horizontalLineTo(5f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(9f, 17f); horizontalLineTo(7f); verticalLineToRelative(-5f); horizontalLineToRelative(2f); verticalLineToRelative(5f); close()
            moveTo(13f, 17f); horizontalLineToRelative(-2f); verticalLineToRelative(-3f); horizontalLineToRelative(2f); verticalLineToRelative(3f); close()
            moveTo(13f, 12f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(17f, 17f); horizontalLineToRelative(-2f); verticalLineTo(7f); horizontalLineToRelative(2f); verticalLineToRelative(10f); close()
        }
    }

    val Archive: ImageVector by lazy {
        vec("Archive") {
            moveTo(20.54f, 5.23f); lineToRelative(-1.39f, -1.68f); curveTo(18.88f, 3.21f, 18.47f, 3f, 18f, 3f); horizontalLineTo(6f)
            curveToRelative(-0.47f, 0f, -0.88f, 0.21f, -1.16f, 0.55f); lineTo(3.46f, 5.23f)
            curveTo(3.17f, 5.57f, 3f, 6.02f, 3f, 6.5f); verticalLineTo(19f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(6.5f)
            curveToRelative(0f, -0.48f, -0.17f, -0.93f, -0.46f, -1.27f); close()
            moveTo(12f, 17.5f); lineTo(6.5f, 12f); horizontalLineTo(10f); verticalLineToRelative(-2f); horizontalLineToRelative(4f)
            verticalLineToRelative(2f); horizontalLineToRelative(3.5f); lineTo(12f, 17.5f); close()
            moveTo(5.12f, 5f); lineToRelative(0.81f, -1f); horizontalLineToRelative(12f); lineToRelative(0.94f, 1f); horizontalLineTo(5.12f); close()
        }
    }

    val Unarchive: ImageVector by lazy {
        vec("Unarchive") {
            moveTo(20.54f, 5.23f); lineToRelative(-1.39f, -1.68f); curveTo(18.88f, 3.21f, 18.47f, 3f, 18f, 3f); horizontalLineTo(6f)
            curveToRelative(-0.47f, 0f, -0.88f, 0.21f, -1.16f, 0.55f); lineTo(3.46f, 5.23f)
            curveTo(3.17f, 5.57f, 3f, 6.02f, 3f, 6.5f); verticalLineTo(19f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(6.5f)
            curveToRelative(0f, -0.48f, -0.17f, -0.93f, -0.46f, -1.27f); close()
            moveTo(12f, 9.5f); lineTo(17.5f, 15f); horizontalLineTo(14f); verticalLineToRelative(2f); horizontalLineToRelative(-4f)
            verticalLineToRelative(-2f); horizontalLineTo(6.5f); lineTo(12f, 9.5f); close()
            moveTo(5.12f, 5f); lineToRelative(0.81f, -1f); horizontalLineToRelative(12f); lineToRelative(0.94f, 1f); horizontalLineTo(5.12f); close()
        }
    }

    val ArrowDownward: ImageVector by lazy {
        vec("ArrowDownward") {
            moveTo(20f, 12f); lineToRelative(-1.41f, -1.41f); lineTo(13f, 16.17f); verticalLineTo(4f); horizontalLineToRelative(-2f)
            verticalLineToRelative(12.17f); lineToRelative(-5.58f, -5.59f); lineTo(4f, 12f); lineToRelative(8f, 8f); lineToRelative(8f, -8f); close()
        }
    }

    val ArrowUpward: ImageVector by lazy {
        vec("ArrowUpward") {
            moveTo(4f, 12f); lineToRelative(1.41f, 1.41f); lineTo(11f, 7.83f); verticalLineTo(20f); horizontalLineToRelative(2f)
            verticalLineTo(7.83f); lineToRelative(5.58f, 5.59f); lineTo(20f, 12f); lineToRelative(-8f, -8f); lineToRelative(-8f, 8f); close()
        }
    }

    val AttachMoney: ImageVector by lazy {
        vec("AttachMoney") {
            moveTo(11.8f, 10.9f); curveToRelative(-2.27f, -0.59f, -3f, -1.2f, -3f, -2.15f)
            curveToRelative(0f, -1.09f, 1.01f, -1.85f, 2.7f, -1.85f); curveToRelative(1.78f, 0f, 2.44f, 0.85f, 2.5f, 2.1f)
            horizontalLineToRelative(2.21f); curveToRelative(-0.07f, -1.72f, -1.12f, -3.3f, -3.21f, -3.81f); verticalLineTo(3f)
            horizontalLineToRelative(-3f); verticalLineToRelative(2.16f); curveToRelative(-1.94f, 0.42f, -3.5f, 1.68f, -3.5f, 3.61f)
            curveToRelative(0f, 2.31f, 1.91f, 3.46f, 4.7f, 4.13f); curveToRelative(2.5f, 0.6f, 3f, 1.48f, 3f, 2.41f)
            curveToRelative(0f, 0.69f, -0.49f, 1.79f, -2.7f, 1.79f); curveToRelative(-2.06f, 0f, -2.87f, -0.92f, -2.98f, -2.1f)
            horizontalLineToRelative(-2.2f); curveToRelative(0.12f, 2.19f, 1.76f, 3.42f, 3.68f, 3.83f); verticalLineTo(21f)
            horizontalLineToRelative(3f); verticalLineToRelative(-2.15f); curveToRelative(1.95f, -0.37f, 3.5f, -1.5f, 3.5f, -3.55f)
            curveToRelative(0f, -2.84f, -2.43f, -3.81f, -4.7f, -4.4f); close()
        }
    }

    val Autorenew: ImageVector by lazy {
        vec("Autorenew") {
            moveTo(12f, 6f); verticalLineToRelative(3f); lineToRelative(4f, -4f); lineToRelative(-4f, -4f); verticalLineToRelative(3f)
            curveToRelative(-4.42f, 0f, -8f, 3.58f, -8f, 8f); curveToRelative(0f, 1.57f, 0.46f, 3.03f, 1.24f, 4.26f)
            lineTo(6.7f, 14.8f); curveToRelative(-0.45f, -0.83f, -0.7f, -1.79f, -0.7f, -2.8f)
            curveToRelative(0f, -3.31f, 2.69f, -6f, 6f, -6f); close()
            moveTo(18.76f, 7.74f); lineTo(17.3f, 9.2f); curveToRelative(0.44f, 0.84f, 0.7f, 1.79f, 0.7f, 2.8f)
            curveToRelative(0f, 3.31f, -2.69f, 6f, -6f, 6f); verticalLineToRelative(-3f); lineToRelative(-4f, 4f); lineToRelative(4f, 4f)
            verticalLineToRelative(-3f); curveToRelative(4.42f, 0f, 8f, -3.58f, 8f, -8f)
            curveToRelative(0f, -1.57f, -0.46f, -3.03f, -1.24f, -4.26f); close()
        }
    }

    val BarChartFilled: ImageVector by lazy {
        vec("BarChartFilled") {
            moveTo(4f, 9f); horizontalLineToRelative(4f); verticalLineToRelative(11f); horizontalLineTo(4f); close()
            moveTo(16f, 13f); horizontalLineToRelative(4f); verticalLineToRelative(7f); horizontalLineToRelative(-4f); close()
            moveTo(10f, 4f); horizontalLineToRelative(4f); verticalLineToRelative(16f); horizontalLineToRelative(-4f); close()
        }
    }

    val BarChartOutlined: ImageVector by lazy {
        vec("BarChartOutlined") {
            moveTo(5f, 9.2f); horizontalLineToRelative(3f); verticalLineTo(19f); horizontalLineTo(5f); close()
            moveTo(10.6f, 5f); horizontalLineToRelative(2.8f); verticalLineToRelative(14f); horizontalLineToRelative(-2.8f); close()
            moveTo(16.2f, 13f); horizontalLineTo(19f); verticalLineToRelative(6f); horizontalLineToRelative(-2.8f); close()
        }
    }

    val BusinessCenter: ImageVector by lazy {
        vec("BusinessCenter") {
            moveTo(10f, 16f); verticalLineToRelative(-1f); horizontalLineTo(3.01f); lineTo(3f, 19f)
            curveToRelative(0f, 1.11f, 0.89f, 2f, 2f, 2f); horizontalLineToRelative(14f); curveToRelative(1.11f, 0f, 2f, -0.89f, 2f, -2f)
            verticalLineToRelative(-4f); horizontalLineToRelative(-7f); verticalLineToRelative(1f); horizontalLineToRelative(-4f); close()
            moveTo(20f, 7f); horizontalLineToRelative(-4.01f); verticalLineTo(5f); lineToRelative(-2f, -2f); horizontalLineToRelative(-4f)
            lineToRelative(-2f, 2f); verticalLineToRelative(2f); horizontalLineTo(4f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(3f); curveToRelative(0f, 1.11f, 0.89f, 2f, 2f, 2f); horizontalLineToRelative(6f); verticalLineToRelative(-2f)
            horizontalLineToRelative(4f); verticalLineToRelative(2f); horizontalLineToRelative(6f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(9f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(14f, 7f); horizontalLineToRelative(-4f); verticalLineTo(5f); horizontalLineToRelative(4f); verticalLineToRelative(2f); close()
        }
    }

    val Calculate: ImageVector by lazy {
        vec("Calculate") {
            moveTo(19f, 3f); horizontalLineTo(5f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(13.03f, 7.06f); lineTo(14.09f, 6f); lineToRelative(1.41f, 1.41f); lineTo(16.91f, 6f); lineToRelative(1.06f, 1.06f)
            lineToRelative(-1.41f, 1.41f); lineToRelative(1.41f, 1.41f); lineToRelative(-1.06f, 1.06f); lineTo(15.5f, 9.54f)
            lineToRelative(-1.41f, 1.41f); lineToRelative(-1.06f, -1.06f); lineToRelative(1.41f, -1.41f); lineToRelative(-1.41f, -1.42f); close()
            moveTo(6.25f, 7.72f); horizontalLineToRelative(5f); verticalLineToRelative(1.5f); horizontalLineToRelative(-5f); verticalLineToRelative(-1.5f); close()
            moveTo(11.5f, 16f); horizontalLineToRelative(-2f); verticalLineToRelative(2f); horizontalLineTo(8f); verticalLineToRelative(-2f)
            horizontalLineTo(6f); verticalLineToRelative(-1.5f); horizontalLineToRelative(2f); verticalLineToRelative(-2f); horizontalLineToRelative(1.5f)
            verticalLineToRelative(2f); horizontalLineToRelative(2f); verticalLineTo(16f); close()
            moveTo(18f, 17.25f); horizontalLineToRelative(-5f); verticalLineToRelative(-1.5f); horizontalLineToRelative(5f); verticalLineToRelative(1.5f); close()
            moveTo(18f, 14.75f); horizontalLineToRelative(-5f); verticalLineToRelative(-1.5f); horizontalLineToRelative(5f); verticalLineToRelative(1.5f); close()
        }
    }

    val CalendarMonthFilled: ImageVector by lazy {
        vec("CalendarMonthFilled") {
            moveTo(19f, 4f); horizontalLineToRelative(-1f); verticalLineTo(2f); horizontalLineToRelative(-2f); verticalLineToRelative(2f)
            horizontalLineTo(8f); verticalLineTo(2f); horizontalLineTo(6f); verticalLineToRelative(2f); horizontalLineTo(5f)
            curveToRelative(-1.11f, 0f, -1.99f, 0.9f, -1.99f, 2f); lineTo(3f, 20f); curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(19f, 20f); horizontalLineTo(5f); verticalLineTo(10f); horizontalLineToRelative(14f); verticalLineToRelative(10f); close()
            moveTo(9f, 14f); horizontalLineTo(7f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(13f, 14f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(17f, 14f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(9f, 18f); horizontalLineTo(7f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(13f, 18f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(17f, 18f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
        }
    }

    val CalendarMonthOutlined: ImageVector by lazy {
        vec("CalendarMonthOutlined") {
            moveTo(19f, 4f); horizontalLineToRelative(-1f); verticalLineTo(2f); horizontalLineToRelative(-2f); verticalLineToRelative(2f)
            horizontalLineTo(8f); verticalLineTo(2f); horizontalLineTo(6f); verticalLineToRelative(2f); horizontalLineTo(5f)
            curveToRelative(-1.11f, 0f, -1.99f, 0.9f, -1.99f, 2f); lineTo(3f, 20f); curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(19f, 20f); horizontalLineTo(5f); verticalLineTo(10f); horizontalLineToRelative(14f); verticalLineToRelative(10f); close()
            moveTo(19f, 8f); horizontalLineTo(5f); verticalLineTo(6f); horizontalLineToRelative(14f); verticalLineToRelative(2f); close()
            moveTo(9f, 14f); horizontalLineTo(7f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(13f, 14f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
            moveTo(17f, 14f); horizontalLineToRelative(-2f); verticalLineToRelative(-2f); horizontalLineToRelative(2f); verticalLineToRelative(2f); close()
        }
    }

    val CalendarToday: ImageVector by lazy {
        vec("CalendarToday") {
            moveTo(20f, 3f); horizontalLineToRelative(-1f); verticalLineTo(1f); horizontalLineToRelative(-2f); verticalLineToRelative(2f)
            horizontalLineTo(7f); verticalLineTo(1f); horizontalLineTo(5f); verticalLineToRelative(2f); horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(16f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(20f, 21f); horizontalLineTo(4f); verticalLineTo(8f); horizontalLineToRelative(16f); verticalLineToRelative(13f); close()
        }
    }

    val Category: ImageVector by lazy {
        vec("Category") {
            moveTo(12f, 2f); lineToRelative(-5.5f, 9f); horizontalLineToRelative(11f); close()
            moveTo(17.5f, 13f); curveToRelative(-2.49f, 0f, -4.5f, 2.01f, -4.5f, 4.5f); reflectiveCurveToRelative(2.01f, 4.5f, 4.5f, 4.5f)
            reflectiveCurveToRelative(4.5f, -2.01f, 4.5f, -4.5f); reflectiveCurveToRelative(-2.01f, -4.5f, -4.5f, -4.5f); close()
            moveTo(3f, 13.5f); horizontalLineToRelative(8f); verticalLineToRelative(8f); horizontalLineTo(3f); close()
        }
    }

    val CompareArrows: ImageVector by lazy {
        vec("CompareArrows", autoMirror = true) {
            moveTo(9.01f, 14f); horizontalLineTo(2f); verticalLineToRelative(2f); horizontalLineToRelative(7.01f); verticalLineToRelative(3f)
            lineTo(13f, 15f); lineToRelative(-3.99f, -4f); verticalLineToRelative(3f); close()
            moveTo(14.99f, 13f); verticalLineToRelative(-3f); horizontalLineTo(22f); verticalLineTo(8f); horizontalLineToRelative(-7.01f)
            verticalLineTo(5f); lineTo(11f, 9f); lineToRelative(3.99f, 4f); close()
        }
    }

    val CreditCard: ImageVector by lazy {
        vec("CreditCard") {
            moveTo(20f, 4f); horizontalLineTo(4f); curveToRelative(-1.11f, 0f, -1.99f, 0.89f, -1.99f, 2f); lineTo(2f, 18f)
            curveToRelative(0f, 1.11f, 0.89f, 2f, 2f, 2f); horizontalLineToRelative(16f); curveToRelative(1.11f, 0f, 2f, -0.89f, 2f, -2f)
            verticalLineTo(6f); curveToRelative(0f, -1.11f, -0.89f, -2f, -2f, -2f); close()
            moveTo(20f, 18f); horizontalLineTo(4f); verticalLineToRelative(-6f); horizontalLineToRelative(16f); verticalLineToRelative(6f); close()
            moveTo(20f, 8f); horizontalLineTo(4f); verticalLineTo(6f); horizontalLineToRelative(16f); verticalLineToRelative(2f); close()
        }
    }

    val CurrencyExchange: ImageVector by lazy {
        vec("CurrencyExchange") {
            moveTo(12.89f, 11.1f); curveToRelative(-1.78f, -0.59f, -2.64f, -0.96f, -2.64f, -1.9f)
            curveToRelative(0f, -1.02f, 1.11f, -1.39f, 1.81f, -1.39f); curveToRelative(1.31f, 0f, 1.79f, 0.99f, 1.9f, 1.34f)
            lineToRelative(1.58f, -0.67f); curveToRelative(-0.15f, -0.44f, -0.82f, -1.91f, -2.66f, -2.23f); verticalLineTo(5f)
            horizontalLineToRelative(-1.75f); verticalLineToRelative(1.26f); curveToRelative(-2.6f, 0.56f, -2.62f, 2.85f, -2.62f, 2.96f)
            curveToRelative(0f, 2.27f, 2.25f, 2.91f, 3.35f, 3.31f); curveToRelative(1.58f, 0.56f, 2.28f, 1.07f, 2.28f, 2.03f)
            curveToRelative(0f, 1.13f, -1.05f, 1.61f, -1.98f, 1.61f); curveToRelative(-1.82f, 0f, -2.34f, -1.87f, -2.4f, -2.09f)
            lineTo(8.1f, 14.63f); curveToRelative(0.63f, 2.19f, 2.28f, 2.78f, 3.02f, 2.96f); verticalLineTo(19f); horizontalLineToRelative(1.75f)
            verticalLineToRelative(-1.24f); curveToRelative(0.52f, -0.09f, 3.02f, -0.59f, 3.02f, -3.22f)
            curveToRelative(0f, -1.39f, -0.6f, -2.61f, -3f, -3.44f); close()
            moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f); reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f); reflectiveCurveTo(17.52f, 2f, 12f, 2f); close()
            moveTo(12f, 20f); curveToRelative(-4.41f, 0f, -8f, -3.59f, -8f, -8f); reflectiveCurveToRelative(3.59f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.59f, 8f, 8f); reflectiveCurveToRelative(-3.59f, 8f, -8f, 8f); close()
        }
    }

    val DashboardFilled: ImageVector by lazy {
        vec("DashboardFilled") {
            moveTo(3f, 13f); horizontalLineToRelative(8f); verticalLineTo(3f); horizontalLineTo(3f); verticalLineToRelative(10f); close()
            moveTo(3f, 21f); horizontalLineToRelative(8f); verticalLineToRelative(-6f); horizontalLineTo(3f); verticalLineToRelative(6f); close()
            moveTo(13f, 21f); horizontalLineToRelative(8f); verticalLineTo(11f); horizontalLineToRelative(-8f); verticalLineToRelative(10f); close()
            moveTo(13f, 3f); verticalLineToRelative(6f); horizontalLineToRelative(8f); verticalLineTo(3f); horizontalLineToRelative(-8f); close()
        }
    }

    val DashboardOutlined: ImageVector by lazy {
        vec("DashboardOutlined") {
            moveTo(19f, 5f); verticalLineToRelative(2f); horizontalLineToRelative(-4f); verticalLineTo(5f); horizontalLineToRelative(4f)
            moveTo(9f, 5f); verticalLineToRelative(6f); horizontalLineTo(5f); verticalLineTo(5f); horizontalLineToRelative(4f)
            moveTo(19f, 13f); verticalLineToRelative(6f); horizontalLineToRelative(-4f); verticalLineToRelative(-6f); horizontalLineToRelative(4f)
            moveTo(9f, 17f); verticalLineToRelative(2f); horizontalLineTo(5f); verticalLineToRelative(-2f); horizontalLineToRelative(4f)
            moveTo(21f, 3f); horizontalLineToRelative(-8f); verticalLineToRelative(6f); horizontalLineToRelative(8f); verticalLineTo(3f); close()
            moveTo(11f, 3f); horizontalLineTo(3f); verticalLineToRelative(10f); horizontalLineToRelative(8f); verticalLineTo(3f); close()
            moveTo(21f, 11f); horizontalLineToRelative(-8f); verticalLineToRelative(10f); horizontalLineToRelative(8f); verticalLineTo(11f); close()
            moveTo(11f, 15f); horizontalLineTo(3f); verticalLineToRelative(6f); horizontalLineToRelative(8f); verticalLineToRelative(-6f); close()
        }
    }

    val DeleteOutline: ImageVector by lazy {
        vec("DeleteOutline") {
            moveTo(6f, 19f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(7f); horizontalLineTo(6f); verticalLineToRelative(12f); close()
            moveTo(8f, 9f); horizontalLineToRelative(8f); verticalLineToRelative(10f); horizontalLineTo(8f); verticalLineTo(9f); close()
            moveTo(15.5f, 4f); lineToRelative(-1f, -1f); horizontalLineToRelative(-5f); lineToRelative(-1f, 1f)
            horizontalLineTo(5f); verticalLineToRelative(2f); horizontalLineToRelative(14f); verticalLineTo(4f); close()
        }
    }

    val DirectionsCar: ImageVector by lazy {
        vec("DirectionsCar") {
            moveTo(18.92f, 6.01f); curveTo(18.72f, 5.42f, 18.16f, 5f, 17.5f, 5f); horizontalLineToRelative(-11f)
            curveToRelative(-0.66f, 0f, -1.21f, 0.42f, -1.42f, 1.01f); lineTo(3f, 12f); verticalLineToRelative(8f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f); horizontalLineToRelative(1f); curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-1f); horizontalLineToRelative(12f); verticalLineToRelative(1f); curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(1f); curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f); verticalLineToRelative(-8f); lineToRelative(-2.08f, -5.99f); close()
            moveTo(6.5f, 16f); curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f); reflectiveCurveTo(5.67f, 13f, 6.5f, 13f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f); reflectiveCurveTo(7.33f, 16f, 6.5f, 16f); close()
            moveTo(17.5f, 16f); curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f); reflectiveCurveToRelative(0.67f, -1.5f, 1.5f, -1.5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f); reflectiveCurveToRelative(-0.67f, 1.5f, -1.5f, 1.5f); close()
            moveTo(5f, 11f); lineToRelative(1.5f, -4.5f); horizontalLineToRelative(11f); lineTo(19f, 11f); horizontalLineTo(5f); close()
        }
    }

    val Download: ImageVector by lazy {
        vec("Download") {
            moveTo(5f, 20f); horizontalLineToRelative(14f); verticalLineToRelative(-2f); horizontalLineTo(5f); verticalLineToRelative(2f); close()
            moveTo(19f, 9f); horizontalLineToRelative(-4f); verticalLineTo(3f); horizontalLineTo(9f); verticalLineToRelative(6f)
            horizontalLineTo(5f); lineToRelative(7f, 7f); lineToRelative(7f, -7f); close()
        }
    }

    val FamilyRestroom: ImageVector by lazy {
        vec("FamilyRestroom") {
            moveTo(16f, 4f); curveToRelative(0f, -1.11f, 0.89f, -2f, 2f, -2f); reflectiveCurveToRelative(2f, 0.89f, 2f, 2f)
            reflectiveCurveToRelative(-0.89f, 2f, -2f, 2f); reflectiveCurveToRelative(-2f, -0.89f, -2f, -2f); close()
            moveTo(20f, 22f); verticalLineToRelative(-6f); horizontalLineToRelative(2.5f); lineToRelative(-2.54f, -7.63f)
            curveTo(19.68f, 7.55f, 18.92f, 7f, 18.06f, 7f); horizontalLineToRelative(-0.12f)
            curveToRelative(-0.86f, 0f, -1.63f, 0.55f, -1.9f, 1.37f); lineToRelative(-0.86f, 2.58f)
            curveTo(16.26f, 11.55f, 17f, 12.68f, 17f, 14f); verticalLineToRelative(8f); horizontalLineToRelative(3f); close()
            moveTo(12.5f, 11.5f); curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f); reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveTo(11f, 9.17f, 11f, 10f); reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f); close()
            moveTo(5.5f, 6f); curveToRelative(1.11f, 0f, 2f, -0.89f, 2f, -2f); reflectiveCurveToRelative(-0.89f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.89f, -2f, 2f); reflectiveCurveToRelative(0.89f, 2f, 2f, 2f); close()
            moveTo(7.5f, 22f); verticalLineToRelative(-7f); horizontalLineTo(9f); verticalLineTo(9f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); horizontalLineTo(4f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(6f); horizontalLineToRelative(1.5f); verticalLineToRelative(7f); horizontalLineToRelative(4f); close()
            moveTo(14f, 22f); verticalLineToRelative(-4f); horizontalLineToRelative(1f); verticalLineToRelative(-4f)
            curveToRelative(0f, -0.82f, -0.68f, -1.5f, -1.5f, -1.5f); horizontalLineToRelative(-2f)
            curveToRelative(-0.82f, 0f, -1.5f, 0.68f, -1.5f, 1.5f); verticalLineToRelative(4f); horizontalLineToRelative(1f)
            verticalLineToRelative(4f); horizontalLineToRelative(3f); close()
        }
    }

    val FilterList: ImageVector by lazy {
        vec("FilterList") {
            moveTo(10f, 18f); horizontalLineToRelative(4f); verticalLineToRelative(-2f); horizontalLineToRelative(-4f); verticalLineToRelative(2f); close()
            moveTo(3f, 6f); verticalLineToRelative(2f); horizontalLineToRelative(18f); verticalLineTo(6f); horizontalLineTo(3f); close()
            moveTo(6f, 13f); horizontalLineToRelative(12f); verticalLineToRelative(-2f); horizontalLineTo(6f); verticalLineToRelative(2f); close()
        }
    }

    val LaptopMac: ImageVector by lazy {
        vec("LaptopMac") {
            moveTo(20f, 18f); curveToRelative(1.1f, 0f, 1.99f, -0.9f, 1.99f, -2f); lineTo(22f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); horizontalLineTo(4f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(11f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineTo(0f); verticalLineToRelative(2f)
            horizontalLineToRelative(24f); verticalLineToRelative(-2f); horizontalLineToRelative(-4f); close()
            moveTo(4f, 5f); horizontalLineToRelative(16f); verticalLineToRelative(11f); horizontalLineTo(4f); verticalLineTo(5f); close()
            moveTo(12f, 19f); curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f); reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f); reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f); close()
        }
    }

    val LocalGroceryStore: ImageVector by lazy {
        vec("LocalGroceryStore") {
            moveTo(7f, 18f); curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f); reflectiveCurveTo(5.9f, 22f, 7f, 22f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f); reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f); close()
            moveTo(1f, 2f); verticalLineToRelative(2f); horizontalLineToRelative(2f); lineToRelative(3.6f, 7.59f)
            lineToRelative(-1.35f, 2.45f); curveToRelative(-0.16f, 0.28f, -0.25f, 0.61f, -0.25f, 0.96f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(12f); verticalLineToRelative(-2f); horizontalLineTo(7.42f)
            curveToRelative(-0.14f, 0f, -0.25f, -0.11f, -0.25f, -0.25f); lineToRelative(0.03f, -0.12f); lineToRelative(0.9f, -1.63f)
            horizontalLineToRelative(7.45f); curveToRelative(0.75f, 0f, 1.41f, -0.41f, 1.75f, -1.03f); lineToRelative(3.58f, -6.49f)
            curveToRelative(0.08f, -0.14f, 0.12f, -0.31f, 0.12f, -0.48f); curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineTo(5.21f); lineToRelative(-0.94f, -2f); horizontalLineTo(1f); close()
            moveTo(17f, 18f); curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f); reflectiveCurveToRelative(0.89f, 2f, 1.99f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f); reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f); close()
        }
    }

    val Logout: ImageVector by lazy {
        vec("Logout", autoMirror = true) {
            moveTo(17f, 7f); lineToRelative(-1.41f, 1.41f); lineTo(18.17f, 11f); horizontalLineTo(8f); verticalLineToRelative(2f)
            horizontalLineToRelative(10.17f); lineToRelative(-2.58f, 2.58f); lineTo(17f, 17f); lineToRelative(5f, -5f); close()
            moveTo(4f, 5f); horizontalLineToRelative(8f); verticalLineTo(3f); horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(14f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f); verticalLineToRelative(-2f); horizontalLineTo(4f); verticalLineTo(5f); close()
        }
    }

    val Palette: ImageVector by lazy {
        vec("Palette") {
            moveTo(12f, 3f); curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f); curveToRelative(0f, 4.97f, 4.03f, 9f, 9f, 9f)
            curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f); curveToRelative(0f, -0.39f, -0.15f, -0.74f, -0.39f, -1.01f)
            curveToRelative(-0.23f, -0.26f, -0.38f, -0.61f, -0.38f, -0.99f); curveToRelative(0f, -0.83f, 0.67f, -1.5f, 1.5f, -1.5f)
            horizontalLineTo(16f); curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f); curveToRelative(0f, -4.42f, -4.03f, -8f, -9f, -8f); close()
            moveTo(6.5f, 12f); curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f); reflectiveCurveTo(5.67f, 9f, 6.5f, 9f)
            reflectiveCurveTo(8f, 9.67f, 8f, 10.5f); reflectiveCurveTo(7.33f, 12f, 6.5f, 12f); close()
            moveTo(9.5f, 8f); curveTo(8.67f, 8f, 8f, 7.33f, 8f, 6.5f); reflectiveCurveTo(8.67f, 5f, 9.5f, 5f)
            reflectiveCurveTo(11f, 5.67f, 11f, 6.5f); reflectiveCurveTo(10.33f, 8f, 9.5f, 8f); close()
            moveTo(14.5f, 8f); curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f); reflectiveCurveTo(13.67f, 5f, 14.5f, 5f)
            reflectiveCurveTo(16f, 5.67f, 16f, 6.5f); reflectiveCurveTo(15.33f, 8f, 14.5f, 8f); close()
            moveTo(17.5f, 12f); curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f); reflectiveCurveTo(16.67f, 9f, 17.5f, 9f)
            reflectiveCurveTo(19f, 9.67f, 19f, 10.5f); reflectiveCurveTo(18.33f, 12f, 17.5f, 12f); close()
        }
    }

    val Payments: ImageVector by lazy {
        vec("Payments") {
            moveTo(19f, 14f); verticalLineTo(6f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); horizontalLineTo(3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(8f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); close()
            moveTo(10f, 13f); curveToRelative(-1.66f, 0f, -3f, -1.34f, -3f, -3f); reflectiveCurveToRelative(1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f); reflectiveCurveToRelative(-1.34f, 3f, -3f, 3f); close()
            moveTo(23f, 7f); verticalLineToRelative(11f); curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f); horizontalLineTo(4f)
            verticalLineToRelative(-2f); horizontalLineToRelative(17f); verticalLineTo(7f); horizontalLineToRelative(2f); close()
        }
    }

    val PhoneAndroid: ImageVector by lazy {
        vec("PhoneAndroid") {
            moveTo(16f, 1f); horizontalLineTo(8f); curveTo(6.34f, 1f, 5f, 2.34f, 5f, 4f); verticalLineToRelative(16f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f); horizontalLineToRelative(8f); curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            verticalLineTo(4f); curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f); close()
            moveTo(14f, 21f); horizontalLineToRelative(-4f); verticalLineToRelative(-1f); horizontalLineToRelative(4f); verticalLineToRelative(1f); close()
            moveTo(17.25f, 18f); horizontalLineTo(6.75f); verticalLineTo(4f); horizontalLineToRelative(10.5f); verticalLineToRelative(14f); close()
        }
    }

    val ReceiptLongFilled: ImageVector by lazy {
        vec("ReceiptLongFilled", autoMirror = true) {
            moveTo(19.5f, 3.5f); lineTo(18f, 2f); lineToRelative(-1.5f, 1.5f); lineTo(15f, 2f); lineToRelative(-1.5f, 1.5f)
            lineTo(12f, 2f); lineToRelative(-1.5f, 1.5f); lineTo(9f, 2f); lineTo(7.5f, 3.5f); lineTo(6f, 2f); verticalLineToRelative(14f)
            horizontalLineTo(3f); verticalLineToRelative(3f); curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f); horizontalLineToRelative(12f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f); verticalLineTo(2f); lineTo(19.5f, 3.5f); close()
            moveTo(15f, 20f); horizontalLineTo(6f); curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f); verticalLineToRelative(-1f)
            horizontalLineToRelative(10f); verticalLineToRelative(2f); close()
            moveTo(19f, 19f); curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f); reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-3f); horizontalLineTo(8f); verticalLineTo(5f); horizontalLineToRelative(11f); verticalLineToRelative(14f); close()
            moveTo(9f, 7f); horizontalLineToRelative(6f); verticalLineToRelative(2f); horizontalLineTo(9f); close()
            moveTo(9f, 10f); horizontalLineToRelative(6f); verticalLineToRelative(2f); horizontalLineTo(9f); close()
        }
    }

    val ReceiptLongOutlined: ImageVector by lazy {
        vec("ReceiptLongOutlined", autoMirror = true) {
            moveTo(19.5f, 3.5f); lineTo(18f, 2f); lineToRelative(-1.5f, 1.5f); lineTo(15f, 2f); lineToRelative(-1.5f, 1.5f)
            lineTo(12f, 2f); lineToRelative(-1.5f, 1.5f); lineTo(9f, 2f); lineTo(7.5f, 3.5f); lineTo(6f, 2f); verticalLineToRelative(14f)
            horizontalLineTo(3f); verticalLineToRelative(3f); curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f); horizontalLineToRelative(12f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f); verticalLineTo(2f); lineTo(19.5f, 3.5f); close()
            moveTo(19f, 19f); curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f); reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-3f); horizontalLineTo(8f); verticalLineTo(5f); horizontalLineToRelative(11f); verticalLineToRelative(14f); close()
            moveTo(9f, 7f); horizontalLineToRelative(6f); verticalLineToRelative(2f); horizontalLineTo(9f); close()
            moveTo(9f, 10f); horizontalLineToRelative(6f); verticalLineToRelative(2f); horizontalLineTo(9f); close()
        }
    }

    val Restaurant: ImageVector by lazy {
        vec("Restaurant") {
            moveTo(11f, 9f); horizontalLineTo(9f); verticalLineTo(2f); horizontalLineTo(7f); verticalLineToRelative(7f); horizontalLineTo(5f)
            verticalLineTo(2f); horizontalLineTo(3f); verticalLineToRelative(7f); curveToRelative(0f, 2.12f, 1.66f, 3.84f, 3.75f, 3.97f)
            verticalLineTo(22f); horizontalLineToRelative(2.5f); verticalLineToRelative(-9.03f)
            curveTo(11.34f, 12.84f, 13f, 11.12f, 13f, 9f); verticalLineTo(2f); horizontalLineToRelative(-2f); verticalLineToRelative(7f); close()
            moveTo(16f, 6f); verticalLineToRelative(8f); horizontalLineToRelative(2.5f); verticalLineToRelative(8f); horizontalLineTo(21f)
            verticalLineTo(2f); curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 4f); close()
        }
    }

    val Savings: ImageVector by lazy {
        vec("Savings") {
            moveTo(19.83f, 7.5f); lineToRelative(-2.27f, -2.27f); curveToRelative(0.07f, -0.42f, 0.18f, -0.81f, 0.32f, -1.15f)
            curveTo(17.96f, 3.9f, 18f, 3.71f, 18f, 3.5f); curveTo(18f, 2.67f, 17.33f, 2f, 16.5f, 2f)
            curveToRelative(-1.64f, 0f, -3.09f, 0.79f, -4f, 2f); lineToRelative(-5f, 0f)
            curveTo(4.46f, 4f, 2f, 6.46f, 2f, 9.5f); verticalLineTo(15f); curveToRelative(0f, 2.24f, 1.32f, 4.16f, 3.22f, 5.03f)
            lineTo(5.78f, 22f); horizontalLineToRelative(2.97f); lineToRelative(0.75f, -2f); horizontalLineToRelative(4f); lineToRelative(0.75f, 2f)
            horizontalLineToRelative(2.97f); lineToRelative(0.57f, -1.97f); curveToRelative(1.13f, -0.52f, 2.02f, -1.43f, 2.52f, -2.53f)
            horizontalLineTo(22f); verticalLineToRelative(-6f); horizontalLineToRelative(-2.17f); verticalLineTo(7.5f); close()
            moveTo(13f, 9f); horizontalLineTo(8f); verticalLineTo(7f); horizontalLineToRelative(5f); verticalLineToRelative(2f); close()
            moveTo(16f, 11f); curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f); reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f); reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f); close()
        }
    }

    val School: ImageVector by lazy {
        vec("School") {
            moveTo(5f, 13.18f); verticalLineToRelative(4f); lineTo(12f, 21f); lineToRelative(7f, -3.82f); verticalLineToRelative(-4f)
            lineTo(12f, 17f); lineToRelative(-7f, -3.82f); close()
            moveTo(12f, 3f); lineTo(1f, 9f); lineToRelative(11f, 6f); lineToRelative(9f, -4.91f); verticalLineTo(17f)
            horizontalLineToRelative(2f); verticalLineTo(9f); lineTo(12f, 3f); close()
        }
    }

    val ShoppingBag: ImageVector by lazy {
        vec("ShoppingBag") {
            moveTo(18f, 6f); horizontalLineToRelative(-2f); curveToRelative(0f, -2.21f, -1.79f, -4f, -4f, -4f)
            reflectiveCurveTo(8f, 3.79f, 8f, 6f); horizontalLineTo(6f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(8f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(12f, 4f); curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f); horizontalLineToRelative(-4f)
            curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f); close()
            moveTo(18f, 20f); horizontalLineTo(6f); verticalLineTo(8f); horizontalLineToRelative(2f); verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f); reflectiveCurveToRelative(1f, -0.45f, 1f, -1f); verticalLineTo(8f)
            horizontalLineToRelative(4f); verticalLineToRelative(2f); curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f); verticalLineTo(8f); horizontalLineToRelative(2f); verticalLineToRelative(12f); close()
        }
    }

    val SwapHoriz: ImageVector by lazy {
        vec("SwapHoriz") {
            moveTo(6.99f, 11f); lineTo(3f, 15f); lineToRelative(3.99f, 4f); verticalLineToRelative(-3f); horizontalLineTo(14f)
            verticalLineToRelative(-2f); horizontalLineTo(6.99f); verticalLineToRelative(-3f); close()
            moveTo(21f, 9f); lineToRelative(-3.99f, -4f); verticalLineToRelative(3f); horizontalLineTo(10f)
            verticalLineToRelative(2f); horizontalLineToRelative(7.01f); verticalLineToRelative(3f); lineTo(21f, 9f); close()
        }
    }

    val Sync: ImageVector by lazy {
        vec("Sync") {
            moveTo(12f, 4f); verticalLineTo(1f); lineTo(8f, 5f); lineToRelative(4f, 4f); verticalLineTo(6f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f); curveToRelative(0f, 1.01f, -0.25f, 1.97f, -0.7f, 2.8f)
            lineToRelative(1.46f, 1.46f); curveTo(19.54f, 15.03f, 20f, 13.57f, 20f, 12f)
            curveToRelative(0f, -4.42f, -3.58f, -8f, -8f, -8f); close()
            moveTo(12f, 18f); curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f); curveToRelative(0f, -1.01f, 0.25f, -1.97f, 0.7f, -2.8f)
            lineTo(5.24f, 7.74f); curveTo(4.46f, 8.97f, 4f, 10.43f, 4f, 12f); curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
            verticalLineToRelative(3f); lineToRelative(4f, -4f); lineToRelative(-4f, -4f); verticalLineToRelative(3f); close()
        }
    }

    val TableChart: ImageVector by lazy {
        vec("TableChart") {
            moveTo(10f, 10.02f); horizontalLineToRelative(5f); verticalLineTo(21f); horizontalLineToRelative(-5f); close()
            moveTo(17f, 21f); horizontalLineToRelative(3f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineToRelative(-9f)
            horizontalLineToRelative(-5f); verticalLineToRelative(11f); close()
            moveTo(20f, 3f); horizontalLineTo(5f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(3f)
            horizontalLineToRelative(19f); verticalLineTo(5f); curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
            moveTo(3f, 19f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(3f); verticalLineTo(10f); horizontalLineTo(3f); verticalLineToRelative(9f); close()
        }
    }

    val TrendingUp: ImageVector by lazy {
        vec("TrendingUp", autoMirror = true) {
            moveTo(16f, 6f); lineToRelative(2.29f, 2.29f); lineToRelative(-4.88f, 4.88f); lineToRelative(-4f, -4f)
            lineTo(2f, 16.59f); lineTo(3.41f, 18f); lineToRelative(6f, -6f); lineToRelative(4f, 4f)
            lineToRelative(6.3f, -6.29f); lineTo(22f, 12f); verticalLineTo(6f); close()
        }
    }

    val Tune: ImageVector by lazy {
        vec("Tune") {
            moveTo(3f, 17f); verticalLineToRelative(2f); horizontalLineToRelative(6f); verticalLineToRelative(-2f); horizontalLineTo(3f); close()
            moveTo(3f, 5f); verticalLineToRelative(2f); horizontalLineToRelative(10f); verticalLineTo(5f); horizontalLineTo(3f); close()
            moveTo(13f, 21f); verticalLineToRelative(-2f); horizontalLineToRelative(8f); verticalLineToRelative(-2f); horizontalLineToRelative(-8f)
            verticalLineToRelative(-2f); horizontalLineToRelative(-2f); verticalLineToRelative(6f); horizontalLineToRelative(2f); close()
            moveTo(7f, 9f); verticalLineToRelative(2f); horizontalLineTo(3f); verticalLineToRelative(2f); horizontalLineToRelative(4f)
            verticalLineToRelative(2f); horizontalLineToRelative(2f); verticalLineTo(9f); horizontalLineTo(7f); close()
            moveTo(21f, 13f); verticalLineToRelative(-2f); horizontalLineTo(11f); verticalLineToRelative(2f); horizontalLineToRelative(10f); close()
            moveTo(15f, 9f); horizontalLineToRelative(2f); verticalLineTo(7f); horizontalLineToRelative(4f); verticalLineTo(5f)
            horizontalLineToRelative(-4f); verticalLineTo(3f); horizontalLineToRelative(-2f); verticalLineToRelative(6f); close()
        }
    }

    val Work: ImageVector by lazy {
        vec("Work") {
            moveTo(20f, 6f); horizontalLineToRelative(-4f); verticalLineTo(4f); curveToRelative(0f, -1.11f, -0.89f, -2f, -2f, -2f)
            horizontalLineToRelative(-4f); curveToRelative(-1.11f, 0f, -2f, 0.89f, -2f, 2f); verticalLineToRelative(2f); horizontalLineTo(4f)
            curveToRelative(-1.11f, 0f, -1.99f, 0.89f, -1.99f, 2f); lineTo(2f, 19f); curveToRelative(0f, 1.11f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(16f); curveToRelative(1.11f, 0f, 2f, -0.89f, 2f, -2f); verticalLineTo(8f)
            curveToRelative(0f, -1.11f, -0.89f, -2f, -2f, -2f); close()
            moveTo(14f, 6f); horizontalLineToRelative(-4f); verticalLineTo(4f); horizontalLineToRelative(4f); verticalLineToRelative(2f); close()
        }
    }
}
