@file:Suppress("MagicNumber", "LongMethod", "MaxLineLength")

package com.bistrio.app.menu.presentation.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private fun icon(name: String, size: Float, build: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, size, size).apply(build).build()

internal val categoryLatteIcon: ImageVector by lazy {
    icon("latte", 72f) {
        addPath(
            pathData = addPathNodes(
                """
M45 42H26m19-18H25.5m20-7H25.14
"""
            ),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round
        )
        addPath(
            pathData = addPathNodes(
                """
M22.034 13.033a1 1 0 0 1 1-1.033h24.93a1 1 0 0 1 .999 1.036L48.856 16L47.34 58.072
a2 2 0 0 1-2 1.928H25.524a2 2 0 0 1-1.999-1.934L22.132 16z
"""
            ),
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.White)
        )
        addPath(
            pathData = addPathNodes(
                """
M24.037 17.036a1 1 0 0 1 1-1.036h20.927a1 1 0 0 1 .999 1.036L45.569 56.07A2 2 0 0 1 43.571 58
H26.473a1 1 0 0 1-1-.964z
"""
            ),
            fill = SolidColor(Color(0xFFA57939))
        )
        addPath(
            pathData = addPathNodes(
                """
M46.108 41h-21.21l-.86-23.964A1 1 0 0 1 25.036 16h20.927a1 1 0 0 1 .999 1.036z
"""
            ),
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color(0xFF6A462F))
        )
        addPath(
            pathData = addPathNodes(
                """
M46.75 23H24.251l-.214-5.964a1 1 0 0 1 1-1.036h20.927a1 1 0 0 1 .999 1.036z
"""
            ),
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.White)
        )
        addPath(
            pathData = addPathNodes(
                """
m22.034 13.033l-1 .033zm26.929.003l-1-.036zM48.856 16l-1-.036L47.82 17h1.037zm0 0l1 .036
l.037-1.036h-1.037zM47.34 58.072l.999.036zm-23.816-.006l-1 .033zM22.132 16l1-.033L23.1 15h-.968z
m0 0l-1 .033l.033.967h.967zm.901-5a2 2 0 0 0-1.998 2.066L23.034 13zm24.93 0h-24.93v2h24.93z
m1.999 2.072A2 2 0 0 0 47.963 11v2zm-.107 2.964l.107-2.964L47.963 13l-.107 2.964zm-1 .964v-2z
m-.998-1.036L46.34 58.036l1.999.072l1.516-42.072zM46.34 58.036a1 1 0 0 1-1 .964v2
a3 3 0 0 0 2.999-2.892zm-1 .964H25.524v2h19.818zm-19.817 0a1 1 0 0 1-1-.967l-1.998.066
A3 3 0 0 0 25.523 61zm-1-.967l-1.391-42.066l-2 .066L22.526 58.1zM22.134 17v-2zm-1.098-3.934
l.098 2.967l1.999-.066l-.1-2.967z
"""
            ),
            fill = SolidColor(Color.Black)
        )
        addPath(
            pathData = addPathNodes(
                """
M34 57h9.535a1 1 0 0 0 1-.964L46 15
"""
            ),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round
        )
    }
}

internal val categoryCoffeeIcon: ImageVector by lazy {
    icon("coffee", 512f) {
        addPath(
            pathData = addPathNodes(
                """
M221.97 54.406c-40.375 0-77.013 8.01-104.345 21.563C90.293 89.52 70.937 109.51 70.937 134
c0 2.57.213 5.094.626 7.563l-.032 5.875c-.555 82.898 16.25 164.612 14.97 244.718
c-.372 23.295 14.294 43.908 38 57.594s56.797 21.5 97.125 21.5c40.357 0 71.338-8.024 92.906-22.03
c21.57-14.008 33.408-34.712 33.408-56.908c0-3.17.054-6.345.125-9.53
c42.143-1.114 75.316-23.45 97.125-52.563c22.235-29.684 34.027-66.306 34.687-99.626
s-9.983-66.91-39.156-80.594c-14.588-6.842-30.593-6.573-49.25-1.125
c-6.16 1.798-12.548 4.25-19.126 7.375c.07-2.93.125-5.86.125-8.75v-6.72c.33-2.214.5-4.484.5-6.78
c0-24.49-19.357-44.478-46.69-58.03c-27.33-13.554-63.937-21.564-104.31-21.564zm0 18.688
c37.87 0 72.087 7.752 96.03 19.625c23.943 11.87 36.28 26.974 36.28 41.28
s-12.337 29.44-36.28 41.313c-23.943 11.87-58.16 19.593-96.03 19.593s-72.09-7.722-96.032-19.594
c-23.943-11.87-36.313-27.006-36.313-41.312s12.37-29.41 36.313-41.28
c23.942-11.874 58.16-19.626 96.03-19.626zm-69.657 39.03c-23.19 6.707-37.907 16.684-37.907 27.814
c0 20.193 48.398 36.562 108.094 36.562s108.063-16.37 108.063-36.563
c0-10.264-12.52-19.546-32.657-26.187c5.266 4.105 8.22 8.692 8.22 13.563
c0 17.186-36.765 31.124-82.126 31.124c-45.36 0-82.125-13.938-82.125-31.125
c0-5.518 3.788-10.693 10.438-15.187zm263.312 68.282c4.34-.023 7.825.793 10.53 2.063
c10.826 5.076 18.406 22.81 17.908 48.124c-.5 25.313-9.714 55.51-26.844 78.375
c-16.296 21.75-38.106 36.352-67.126 37.905c4.352-49.843 14.23-100.49 19.28-147.844
c20.724-13.842 35.894-18.567 46.25-18.624z
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}

internal val categoryPastryIcon: ImageVector by lazy {
    icon("pastry", 24f) {
        addPath(
            pathData = addPathNodes(
                """
M5.046 2.737A2.58 2.58 0 0 1 6.6 2.25c.649 0 1.199.181 1.623.55c.413.358.634.83.757 1.28
c.166.609.181 1.32.177 1.902q.322.122.585.356c.334.297.544.685.696 1.052l.805 1.765
c.957-.042 1.89.475 2.507 1.086c.624.617 1.154 1.557 1.1 2.53l1.758.79
c.368.152.757.362 1.054.697q.234.262.356.585c.582-.005 1.293.011 1.902.177
c.45.123.922.344 1.28.757c.369.424.55.974.55 1.623c0 .6-.173 1.123-.487 1.553
c-.309.422-.725.718-1.162.925c-.684.323-1.487.463-2.225.506c-.092.206-.213.4-.372.573
c-.554.609-1.389.793-2.354.793h-.035c-1.6-.076-3.201-.734-4.456-1.71a2.3 2.3 0 0 1-.35.15
c-.545.182-1.12.152-1.657.016c-1.06-.27-2.143-1.001-3.003-1.858s-1.595-1.938-1.863-3
c-.136-.539-.161-1.116.026-1.663q.06-.178.15-.342c-.976-1.255-1.636-2.859-1.711-4.458L2.25 8.85
c0-.965.184-1.8.793-2.354a2.1 2.1 0 0 1 .573-.372c.043-.738.183-1.541.506-2.225
c.207-.437.503-.853.924-1.162m-.555 4.675c-.225.048-.356.117-.438.192c-.13.12-.3.407-.303 1.228
c.06 1.205.554 2.458 1.303 3.468l4.77-2.644L9.068 8l-.012-.026c-.117-.286-.221-.436-.31-.515
C8.68 7.4 8.59 7.35 8.4 7.35H5.25a4 4 0 0 0-.759.062M11.7 18.948c1.01.75 2.262 1.241 3.468 1.302
c.82-.002 1.108-.172 1.228-.303c.075-.082.144-.213.192-.438l.004-.02a4 4 0 0 0 .058-.739V15.6
c0-.191-.05-.28-.108-.345c-.08-.09-.23-.194-.516-.311l-.023-.01l-1.663-.749z
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}

internal val categoryTeaIcon: ImageVector by lazy {
    icon("tea", 24f) {
        addPath(
            pathData = addPathNodes(
                """
M4 19h16v2H4zM20 8V5h-2v3zm0-5c.6 0 1 .2 1.4.6s.6.9.6 1.4v3c0 .6-.2 1-.6 1.4s-.8.6-1.4.6h-2v3
c0 1.1-.4 2-1.2 2.8S15.1 17 14 17H8c-1.1 0-2-.4-2.8-1.2S4 14.1 4 13V3h5v2.4L7.2 6.8
c-.1.1-.2.3-.2.4v4.3c0 .3.2.5.5.5h4c.3 0 .5-.2.5-.5V7.2c0-.2-.1-.3-.2-.4L10 5.4V3z
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}

internal val categoryFrappeIcon: ImageVector by lazy {
    icon("frappe", 24f) {
        addPath(
            pathData = addPathNodes(
                """
M10 4v3h8V4zM8 2h13v1l-1 1v16l1 1v1H7v-1l1-1v-1.4l-3.8-1.77C3.5 16.5 3 15.82 3 15V8
a2 2 0 0 1 2-2h3V4L7 3V2zM5 15l3 1.39V8H5z
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}

internal val categorySmoothiesIcon: ImageVector by lazy {
    icon("smoothies", 16f) {
        addPath(
            pathData = addPathNodes(
                """
M12.1 5.01a1 1 0 0 1 .89 1.093l-.675 6.84c-.036.366-.068.698-.117.973a2.5 2.5 0 0 1-.307.879
a2.5 2.5 0 0 1-1.08.974a2.5 2.5 0 0 1-.903.219c-.278.022-.612.022-.98.022h-1.87
c-.368 0-.702 0-.98-.022a2.5 2.5 0 0 1-.903-.219a2.53 2.53 0 0 1-1.08-.974
a2.6 2.6 0 0 1-.307-.879c-.049-.274-.081-.606-.117-.973l-.675-6.84a1 1 0 0 1 .995-1.099h8
l.106.006zm-7.43 7.83c.076.764.114 1.15.287 1.44c.153.254.377.458.645.585
c.304.144.689.144 1.46.144h1.87l.509-.002c.372-.006.623-.026.829-.095l.119-.047
c.234-.11.435-.28.584-.492l.06-.092c.13-.217.185-.486.235-.93l.052-.506l.675-6.84h-8l.675 6.84z
"""
            ),
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.Black)
        )
        addPath(
            pathData = addPathNodes(
                """
M10.4 1.2c.411-1.23 1.98-1.6 2.9-.684l2.33 2.33c.165.165.247.247.285.339c.05.122.05.26 0 .383
c-.038.092-.121.174-.285.339s-.247.247-.339.285a.5.5 0 0 1-.383 0c-.092-.038-.174-.121-.339-.285
l-2.33-2.33a.25.25 0 0 0-.414.098l-.442 1.33h-1.58l.601-1.8z
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}

internal val categoryConfectioneryIcon: ImageVector by lazy {
    icon("confectionery", 8f) {
        addPath(
            pathData = addPathNodes(
                """
M1 4v1h7V4M1 6v1h7V6M0 8V3l2-2l6 2v5
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}

internal val categoryOtherIcon: ImageVector by lazy {
    icon("other", 24f) {
        addPath(
            pathData = addPathNodes(
                """
M11 9H9V2H7v7H5V2H3v7c0 2.12 1.66 3.84 3.75 3.97V22h2.5v-9.03C11.34 12.84 13 11.12 13 9V2h-2z
m5-3v8h2.5v8H21V2c-2.76 0-5 2.24-5 4
"""
            ),
            fill = SolidColor(Color.Black)
        )
    }
}
