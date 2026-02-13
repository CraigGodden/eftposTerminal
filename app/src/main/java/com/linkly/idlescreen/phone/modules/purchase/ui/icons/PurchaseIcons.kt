package com.linkly.idlescreen.phone.modules.purchase.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Embedded icon resources for the purchase plugin.
 * These icons are embedded directly as ImageVectors so users don't need to reference R.drawable.
 */
object PurchaseIcons {

    val Purchase: ImageVector by lazy {
        ImageVector.Builder(
            name = "Purchase",
            defaultWidth = 44.dp,
            defaultHeight = 44.dp,
            viewportWidth = 44f,
            viewportHeight = 44f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(35.264f, 10.184f)
                horizontalLineTo(32.072f)
                verticalLineTo(9.941f)
                curveTo(32.072f, 4.46f, 27.554f, 0f, 22f, 0f)
                curveTo(16.446f, 0f, 11.927f, 4.46f, 11.927f, 9.941f)
                verticalLineTo(10.184f)
                horizontalLineTo(8.736f)
                curveTo(5.485f, 10.184f, 2.841f, 12.794f, 2.841f, 16f)
                lineTo(1f, 38.183f)
                curveTo(1f, 41.39f, 3.644f, 44f, 6.895f, 44f)
                horizontalLineTo(37.105f)
                curveTo(40.356f, 44f, 43f, 41.39f, 43f, 38.183f)
                lineTo(41.159f, 16f)
                curveTo(41.159f, 12.794f, 38.515f, 10.184f, 35.264f, 10.184f)
                close()
                moveTo(14.875f, 9.941f)
                curveTo(14.875f, 6.063f, 18.07f, 2.909f, 22f, 2.909f)
                curveTo(25.93f, 2.909f, 29.125f, 6.063f, 29.125f, 9.941f)
                verticalLineTo(10.184f)
                horizontalLineTo(14.879f)
                verticalLineTo(9.941f)
                horizontalLineTo(14.875f)
                close()
                moveTo(40.053f, 38.183f)
                curveTo(40.053f, 39.786f, 38.729f, 41.091f, 37.105f, 41.091f)
                horizontalLineTo(6.895f)
                curveTo(5.271f, 41.091f, 3.947f, 39.786f, 3.947f, 38.183f)
                lineTo(5.789f, 16f)
                curveTo(5.789f, 14.397f, 7.113f, 13.092f, 8.736f, 13.092f)
                horizontalLineTo(35.264f)
                curveTo(36.888f, 13.092f, 38.211f, 14.397f, 38.211f, 16f)
                lineTo(40.053f, 38.183f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(31f, 21f)
                verticalLineTo(21.214f)
                curveTo(31f, 26.059f, 26.962f, 30f, 22f, 30f)
                curveTo(17.038f, 30f, 13f, 26.059f, 13f, 21.214f)
                verticalLineTo(21f)
                horizontalLineTo(15.637f)
                verticalLineTo(21.214f)
                horizontalLineTo(15.634f)
                curveTo(15.634f, 24.642f, 18.489f, 27.43f, 22f, 27.43f)
                curveTo(25.511f, 27.43f, 28.366f, 24.642f, 28.366f, 21.214f)
                verticalLineTo(21f)
                horizontalLineTo(31f)
                close()
            }
        }.build()
    }

    val Refund: ImageVector by lazy {
        ImageVector.Builder(
            name = "Refund",
            defaultWidth = 44.dp,
            defaultHeight = 44.dp,
            viewportWidth = 44f,
            viewportHeight = 44f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(22f, 0f)
                curveTo(16.556f, 0f, 11.291f, 2.047f, 7.271f, 5.664f)
                lineTo(7.077f, 3.99f)
                curveTo(6.924f, 2.67f, 5.25f, 2.193f, 4.426f, 3.233f)
                curveTo(4.18f, 3.542f, 4.068f, 3.938f, 4.113f, 4.333f)
                lineTo(4.676f, 9.221f)
                curveTo(4.769f, 10.042f, 5.511f, 10.627f, 6.328f, 10.534f)
                lineTo(11.216f, 9.971f)
                curveTo(11.608f, 9.926f, 11.969f, 9.725f, 12.216f, 9.415f)
                curveTo(13.043f, 8.375f, 12.197f, 6.854f, 10.873f, 7.006f)
                lineTo(10.113f, 7.096f)
                curveTo(13.469f, 4.426f, 17.663f, 2.935f, 21.996f, 2.935f)
                curveTo(32.508f, 2.935f, 41.062f, 11.488f, 41.062f, 22f)
                curveTo(41.062f, 32.512f, 32.508f, 41.065f, 21.996f, 41.065f)
                curveTo(11.485f, 41.065f, 2.935f, 32.512f, 2.935f, 22f)
                curveTo(2.935f, 21.191f, 2.278f, 20.535f, 1.469f, 20.535f)
                curveTo(0.66f, 20.535f, 0.004f, 21.191f, 0.004f, 22f)
                curveTo(0.004f, 34.13f, 9.874f, 44f, 22.004f, 44f)
                curveTo(34.134f, 44f, 44.004f, 34.13f, 44.004f, 22f)
                curveTo(44.004f, 9.87f, 34.13f, 0f, 22f, 0f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(22.224f, 27.404f)
                curveTo(21.434f, 27.404f, 19.559f, 27.166f, 19.251f, 24.951f)
                curveTo(19.184f, 24.457f, 18.729f, 24.161f, 18.319f, 24.34f)
                lineTo(16.44f, 25.172f)
                curveTo(16.12f, 25.311f, 15.942f, 25.697f, 16.017f, 26.075f)
                curveTo(16.495f, 28.492f, 18.177f, 30.194f, 20.569f, 30.724f)
                verticalLineTo(32f)
                horizontalLineTo(23.665f)
                verticalLineTo(30.769f)
                curveTo(26.358f, 30.239f, 28f, 28.24f, 28f, 25.423f)
                curveTo(28f, 20.935f, 23.874f, 20.32f, 22.516f, 20.118f)
                curveTo(21.679f, 19.996f, 19.728f, 19.57f, 19.728f, 18.303f)
                curveTo(19.728f, 17.261f, 20.937f, 16.641f, 22.105f, 16.641f)
                curveTo(23.274f, 16.641f, 24.569f, 17.27f, 24.66f, 19.026f)
                curveTo(24.684f, 19.439f, 24.983f, 19.767f, 25.351f, 19.767f)
                horizontalLineTo(27.222f)
                curveTo(27.609f, 19.767f, 27.921f, 19.408f, 27.913f, 18.968f)
                curveTo(27.866f, 16.043f, 26.255f, 13.932f, 23.665f, 13.325f)
                verticalLineTo(12f)
                horizontalLineTo(20.569f)
                verticalLineTo(13.325f)
                curveTo(18.098f, 13.909f, 16.475f, 15.877f, 16.475f, 18.384f)
                curveTo(16.475f, 21.277f, 18.469f, 23.056f, 22.405f, 23.662f)
                curveTo(24.557f, 23.986f, 24.739f, 24.749f, 24.739f, 25.446f)
                curveTo(24.739f, 26.883f, 23.44f, 27.4f, 22.224f, 27.4f)
                verticalLineTo(27.404f)
                close()
            }
        }.build()
    }

    val CashOut: ImageVector by lazy {
        ImageVector.Builder(
            name = "CashOut",
            defaultWidth = 44.dp,
            defaultHeight = 44.dp,
            viewportWidth = 44f,
            viewportHeight = 44f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(42.927f, 5.192f)
                lineTo(40.351f, 19.097f)
                curveTo(39.967f, 21.178f, 38.148f, 22.686f, 36.033f, 22.686f)
                horizontalLineTo(35.952f)
                verticalLineTo(38.146f)
                curveTo(35.952f, 41.373f, 33.325f, 44f, 30.097f, 44f)
                horizontalLineTo(13.904f)
                curveTo(10.676f, 44f, 8.049f, 41.373f, 8.049f, 38.146f)
                verticalLineTo(22.686f)
                horizontalLineTo(7.968f)
                curveTo(5.853f, 22.686f, 4.034f, 21.175f, 3.65f, 19.097f)
                lineTo(1.074f, 5.192f)
                curveTo(0.836f, 3.904f, 1.18f, 2.591f, 2.014f, 1.584f)
                curveTo(2.852f, 0.578f, 4.082f, 0f, 5.392f, 0f)
                horizontalLineTo(38.605f)
                curveTo(39.916f, 0f, 41.145f, 0.578f, 41.983f, 1.584f)
                curveTo(42.821f, 2.591f, 43.161f, 3.904f, 42.924f, 5.192f)
                horizontalLineTo(42.927f)
                close()
                moveTo(10.976f, 38.146f)
                curveTo(10.976f, 39.759f, 12.29f, 41.073f, 13.904f, 41.073f)
                horizontalLineTo(30.097f)
                curveTo(31.711f, 41.073f, 33.025f, 39.759f, 33.025f, 38.146f)
                verticalLineTo(15.851f)
                curveTo(33.025f, 14.237f, 31.711f, 12.924f, 30.097f, 12.924f)
                horizontalLineTo(13.904f)
                curveTo(12.29f, 12.924f, 10.976f, 14.237f, 10.976f, 15.851f)
                verticalLineTo(38.146f)
                close()
                moveTo(39.733f, 3.458f)
                curveTo(39.568f, 3.26f, 39.206f, 2.931f, 38.605f, 2.931f)
                horizontalLineTo(5.392f)
                curveTo(4.795f, 2.931f, 4.429f, 3.26f, 4.265f, 3.458f)
                curveTo(4.1f, 3.655f, 3.84f, 4.073f, 3.95f, 4.662f)
                lineTo(6.526f, 18.566f)
                curveTo(6.654f, 19.261f, 7.262f, 19.763f, 7.964f, 19.763f)
                horizontalLineTo(8.045f)
                verticalLineTo(15.851f)
                curveTo(8.045f, 12.624f, 10.672f, 9.997f, 13.9f, 9.997f)
                horizontalLineTo(30.094f)
                curveTo(33.321f, 9.997f, 35.949f, 12.624f, 35.949f, 15.851f)
                verticalLineTo(19.763f)
                horizontalLineTo(36.029f)
                curveTo(36.735f, 19.763f, 37.339f, 19.257f, 37.467f, 18.566f)
                lineTo(40.044f, 4.662f)
                curveTo(40.153f, 4.076f, 39.894f, 3.655f, 39.729f, 3.458f)
                horizontalLineTo(39.733f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(26.323f, 26.814f)
                curveTo(26.323f, 27.472f, 26.133f, 29.035f, 24.361f, 29.291f)
                curveTo(23.966f, 29.347f, 23.729f, 29.725f, 23.872f, 30.068f)
                lineTo(24.537f, 31.634f)
                curveTo(24.649f, 31.9f, 24.958f, 32.048f, 25.26f, 31.986f)
                curveTo(27.193f, 31.588f, 28.555f, 30.186f, 28.979f, 28.192f)
                horizontalLineTo(30f)
                verticalLineTo(25.613f)
                horizontalLineTo(29.015f)
                curveTo(28.591f, 23.369f, 26.992f, 22f, 24.739f, 22f)
                curveTo(21.148f, 22f, 20.656f, 25.438f, 20.494f, 26.57f)
                curveTo(20.397f, 27.268f, 20.056f, 28.893f, 19.042f, 28.893f)
                curveTo(18.208f, 28.893f, 17.712f, 27.886f, 17.712f, 26.912f)
                curveTo(17.712f, 25.938f, 18.216f, 24.859f, 19.621f, 24.784f)
                curveTo(19.951f, 24.764f, 20.214f, 24.514f, 20.214f, 24.208f)
                verticalLineTo(22.648f)
                curveTo(20.214f, 22.326f, 19.926f, 22.066f, 19.574f, 22.072f)
                curveTo(17.235f, 22.112f, 15.545f, 23.454f, 15.06f, 25.613f)
                horizontalLineTo(14f)
                verticalLineTo(28.192f)
                horizontalLineTo(15.06f)
                curveTo(15.527f, 30.252f, 17.101f, 31.604f, 19.107f, 31.604f)
                curveTo(21.421f, 31.604f, 22.845f, 29.942f, 23.33f, 26.662f)
                curveTo(23.588f, 24.869f, 24.199f, 24.718f, 24.757f, 24.718f)
                curveTo(25.907f, 24.718f, 26.32f, 25.8f, 26.32f, 26.814f)
                horizontalLineTo(26.323f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(27.854f, 5.051f)
                horizontalLineTo(12.146f)
                curveTo(11.515f, 5.051f, 11f, 5.725f, 11f, 6.551f)
                curveTo(11f, 7.377f, 11.515f, 8.051f, 12.146f, 8.051f)
                horizontalLineTo(27.854f)
                curveTo(28.485f, 8.051f, 29f, 7.377f, 29f, 6.551f)
                curveTo(29f, 5.725f, 28.485f, 5.051f, 27.854f, 5.051f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(32.492f, 7.983f)
                curveTo(33.315f, 7.983f, 33.983f, 7.315f, 33.983f, 6.492f)
                curveTo(33.983f, 5.668f, 33.315f, 5f, 32.492f, 5f)
                curveTo(31.668f, 5f, 31f, 5.668f, 31f, 6.492f)
                curveTo(31f, 7.315f, 31.668f, 7.983f, 32.492f, 7.983f)
                close()
            }
        }.build()
    }

    val Moto: ImageVector by lazy {
        ImageVector.Builder(
            name = "Moto",
            defaultWidth = 44.dp,
            defaultHeight = 44.dp,
            viewportWidth = 44f,
            viewportHeight = 44f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(24.979f, 31.412f)
                horizontalLineTo(36.524f)
                curveTo(37.352f, 31.412f, 38.019f, 30.744f, 38.019f, 29.916f)
                curveTo(38.019f, 29.088f, 37.348f, 28.421f, 36.524f, 28.421f)
                horizontalLineTo(24.979f)
                curveTo(24.152f, 28.421f, 23.484f, 29.088f, 23.484f, 29.916f)
                curveTo(23.484f, 30.744f, 24.155f, 31.412f, 24.979f, 31.412f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(36.524f, 35.036f)
                horizontalLineTo(29.055f)
                curveTo(28.227f, 35.036f, 27.56f, 35.703f, 27.56f, 36.531f)
                curveTo(27.56f, 37.359f, 28.231f, 38.026f, 29.055f, 38.026f)
                horizontalLineTo(36.524f)
                curveTo(37.352f, 38.026f, 38.019f, 37.359f, 38.019f, 36.531f)
                curveTo(38.019f, 35.703f, 37.348f, 35.036f, 36.524f, 35.036f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(37.266f, 12.752f)
                horizontalLineTo(18.353f)
                verticalLineTo(4.128f)
                curveTo(18.383f, 3.565f, 18.294f, 3.013f, 18.088f, 2.487f)
                curveTo(17.887f, 1.961f, 17.581f, 1.492f, 17.182f, 1.093f)
                curveTo(16.783f, 0.694f, 16.317f, 0.388f, 15.792f, 0.183f)
                curveTo(15.273f, -0.019f, 8.349f, -0.052f, 7.581f, 0.071f)
                curveTo(5.429f, 0.436f, 3.479f, 1.562f, 2.088f, 3.244f)
                curveTo(0.694f, 4.926f, -0.045f, 7.051f, 0f, 9.229f)
                verticalLineTo(34.685f)
                curveTo(-0.004f, 35.278f, 0.052f, 35.879f, 0.168f, 36.453f)
                curveTo(0.541f, 38.59f, 1.663f, 40.528f, 3.337f, 41.912f)
                curveTo(5.008f, 43.295f, 7.129f, 44.041f, 9.288f, 44f)
                horizontalLineTo(27.381f)
                horizontalLineTo(37.266f)
                curveTo(40.983f, 44f, 44f, 40.987f, 44f, 37.273f)
                verticalLineTo(19.483f)
                curveTo(44f, 15.765f, 40.987f, 12.756f, 37.266f, 12.756f)
                verticalLineTo(12.752f)
                close()
                moveTo(15.385f, 40.443f)
                curveTo(15.333f, 40.588f, 15.251f, 40.719f, 15.143f, 40.831f)
                curveTo(15.038f, 40.939f, 14.904f, 41.028f, 14.762f, 41.08f)
                curveTo(14.621f, 41.136f, 14.464f, 41.159f, 14.292f, 41.147f)
                horizontalLineTo(13.26f)
                curveTo(13.193f, 41.147f, 9.59f, 41.147f, 8.759f, 41.065f)
                curveTo(7.141f, 40.987f, 5.645f, 40.29f, 4.545f, 39.1f)
                curveTo(3.445f, 37.911f, 2.867f, 36.363f, 2.92f, 34.738f)
                verticalLineTo(9.285f)
                curveTo(2.856f, 7.756f, 3.363f, 6.264f, 4.344f, 5.09f)
                curveTo(5.325f, 3.915f, 6.701f, 3.151f, 8.215f, 2.938f)
                curveTo(8.796f, 2.86f, 12.447f, 2.845f, 14.304f, 2.845f)
                curveTo(14.457f, 2.834f, 14.609f, 2.856f, 14.751f, 2.908f)
                curveTo(14.893f, 2.961f, 15.023f, 3.046f, 15.132f, 3.155f)
                curveTo(15.24f, 3.263f, 15.322f, 3.393f, 15.378f, 3.535f)
                curveTo(15.43f, 3.68f, 15.452f, 3.829f, 15.441f, 4.005f)
                verticalLineTo(11.541f)
                curveTo(15.441f, 12.122f, 15.21f, 12.823f, 14.117f, 12.849f)
                horizontalLineTo(13.688f)
                curveTo(13.181f, 12.838f, 12.674f, 12.876f, 12.171f, 12.965f)
                curveTo(11.298f, 13.133f, 10.504f, 13.603f, 9.934f, 14.285f)
                curveTo(9.363f, 14.967f, 9.042f, 15.833f, 9.035f, 16.724f)
                verticalLineTo(27.284f)
                curveTo(9.054f, 28.298f, 9.453f, 29.253f, 10.161f, 29.976f)
                curveTo(10.87f, 30.699f, 11.817f, 31.121f, 12.838f, 31.162f)
                horizontalLineTo(14.233f)
                curveTo(14.393f, 31.139f, 14.561f, 31.162f, 14.714f, 31.214f)
                curveTo(14.867f, 31.266f, 15.008f, 31.356f, 15.12f, 31.471f)
                curveTo(15.232f, 31.587f, 15.322f, 31.729f, 15.37f, 31.881f)
                curveTo(15.422f, 32.034f, 15.437f, 32.202f, 15.415f, 32.362f)
                verticalLineTo(32.385f)
                verticalLineTo(32.407f)
                curveTo(15.441f, 35.084f, 15.441f, 37.564f, 15.441f, 39.965f)
                verticalLineTo(39.992f)
                curveTo(15.456f, 40.144f, 15.441f, 40.297f, 15.385f, 40.443f)
                close()
                moveTo(41.084f, 37.27f)
                curveTo(41.084f, 39.373f, 39.373f, 41.084f, 37.27f, 41.084f)
                horizontalLineTo(18.35f)
                curveTo(18.35f, 41.017f, 18.35f, 32.146f, 18.35f, 32.146f)
                curveTo(18.35f, 31.184f, 17.999f, 30.259f, 17.361f, 29.543f)
                curveTo(16.724f, 28.824f, 15.847f, 28.365f, 14.882f, 28.25f)
                curveTo(14.494f, 28.22f, 14.099f, 28.22f, 13.729f, 28.25f)
                horizontalLineTo(13.174f)
                curveTo(13.01f, 28.264f, 12.838f, 28.242f, 12.682f, 28.186f)
                curveTo(12.521f, 28.13f, 12.38f, 28.041f, 12.26f, 27.921f)
                curveTo(12.141f, 27.806f, 12.048f, 27.66f, 11.988f, 27.504f)
                curveTo(11.928f, 27.347f, 11.917f, 25.367f, 11.917f, 25.367f)
                horizontalLineTo(41.091f)
                verticalLineTo(37.27f)
                horizontalLineTo(41.084f)
                close()
                moveTo(41.084f, 22.451f)
                horizontalLineTo(11.91f)
                curveTo(11.91f, 22.451f, 11.891f, 16.671f, 11.947f, 16.496f)
                curveTo(12.003f, 16.321f, 12.104f, 16.157f, 12.231f, 16.026f)
                curveTo(12.361f, 15.896f, 12.521f, 15.795f, 12.697f, 15.736f)
                curveTo(12.872f, 15.676f, 13.062f, 15.657f, 13.245f, 15.683f)
                horizontalLineTo(13.267f)
                lineTo(37.27f, 15.668f)
                curveTo(39.373f, 15.668f, 41.084f, 17.38f, 41.084f, 19.483f)
                verticalLineTo(22.455f)
                verticalLineTo(22.451f)
                close()
            }
        }.build()
    }

    val PreAuth: ImageVector by lazy {
        ImageVector.Builder(
            name = "PreAuth",
            defaultWidth = 44.dp,
            defaultHeight = 45.dp,
            viewportWidth = 44f,
            viewportHeight = 45f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(24.599f, 44.047f)
                horizontalLineTo(36.412f)
                curveTo(40.596f, 44.047f, 44f, 40.643f, 44f, 36.459f)
                verticalLineTo(7.635f)
                curveTo(44f, 3.452f, 40.596f, 0.047f, 36.412f, 0.047f)
                horizontalLineTo(10.422f)
                curveTo(6.238f, 0.047f, 2.834f, 3.452f, 2.834f, 7.635f)
                verticalLineTo(17.834f)
                curveTo(2.834f, 18.688f, 3.531f, 19.385f, 4.385f, 19.385f)
                curveTo(5.239f, 19.385f, 5.936f, 18.688f, 5.936f, 17.834f)
                verticalLineTo(7.635f)
                curveTo(5.936f, 5.163f, 7.95f, 3.149f, 10.422f, 3.149f)
                horizontalLineTo(36.408f)
                curveTo(38.88f, 3.149f, 40.894f, 5.163f, 40.894f, 7.635f)
                verticalLineTo(36.459f)
                curveTo(40.894f, 38.931f, 38.88f, 40.945f, 36.408f, 40.945f)
                horizontalLineTo(24.595f)
                curveTo(23.741f, 40.945f, 23.044f, 41.642f, 23.044f, 42.496f)
                curveTo(23.044f, 43.35f, 23.741f, 44.047f, 24.595f, 44.047f)
                horizontalLineTo(24.599f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(34.048f, 11.841f)
                horizontalLineTo(12.79f)
                curveTo(11.936f, 11.841f, 11.239f, 12.539f, 11.239f, 13.392f)
                curveTo(11.239f, 14.246f, 11.936f, 14.944f, 12.79f, 14.944f)
                horizontalLineTo(34.048f)
                curveTo(34.902f, 14.944f, 35.599f, 14.246f, 35.599f, 13.392f)
                curveTo(35.599f, 12.539f, 34.902f, 11.841f, 34.048f, 11.841f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(34.048f, 20.772f)
                horizontalLineTo(26.557f)
                curveTo(25.703f, 20.772f, 25.005f, 21.469f, 25.005f, 22.323f)
                curveTo(25.005f, 23.177f, 25.703f, 23.874f, 26.557f, 23.874f)
                horizontalLineTo(34.048f)
                curveTo(34.902f, 23.874f, 35.599f, 23.177f, 35.599f, 22.323f)
                curveTo(35.599f, 21.469f, 34.902f, 20.772f, 34.048f, 20.772f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF024042)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(34.048f, 29.699f)
                horizontalLineTo(26.557f)
                curveTo(25.703f, 29.699f, 25.005f, 30.396f, 25.005f, 31.25f)
                curveTo(25.005f, 32.104f, 25.703f, 32.801f, 26.557f, 32.801f)
                horizontalLineTo(34.048f)
                curveTo(34.902f, 32.801f, 35.599f, 32.104f, 35.599f, 31.25f)
                curveTo(35.599f, 30.396f, 34.902f, 29.699f, 34.048f, 29.699f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFF00A26D)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(20.222f, 37.487f)
                curveTo(21.365f, 36.105f, 21.993f, 34.332f, 21.993f, 32.499f)
                verticalLineTo(25.243f)
                curveTo(21.993f, 24.582f, 21.718f, 23.935f, 21.243f, 23.47f)
                curveTo(20.767f, 23.009f, 20.117f, 22.744f, 19.446f, 22.761f)
                curveTo(15.8f, 22.848f, 12.835f, 19.433f, 12.508f, 19.042f)
                curveTo(12.133f, 18.59f, 11.579f, 18.334f, 10.995f, 18.334f)
                curveTo(10.41f, 18.334f, 9.857f, 18.59f, 9.482f, 19.042f)
                curveTo(9.163f, 19.425f, 6.276f, 22.761f, 2.67f, 22.761f)
                horizontalLineTo(2.539f)
                curveTo(2.539f, 22.761f, 2.509f, 22.761f, 2.491f, 22.761f)
                curveTo(1.842f, 22.761f, 1.205f, 23.018f, 0.743f, 23.47f)
                curveTo(0.267f, 23.935f, -0.007f, 24.578f, -0.007f, 25.243f)
                verticalLineTo(32.499f)
                curveTo(-0.007f, 34.328f, 0.621f, 36.096f, 1.754f, 37.474f)
                curveTo(3.525f, 39.62f, 6.132f, 41.484f, 9.516f, 43.018f)
                curveTo(10.45f, 43.439f, 11.531f, 43.439f, 12.464f, 43.018f)
                curveTo(15.84f, 41.488f, 18.447f, 39.629f, 20.213f, 37.487f)
                horizontalLineTo(20.222f)
                close()
                moveTo(18.364f, 32.503f)
                curveTo(18.364f, 33.498f, 18.029f, 34.454f, 17.418f, 35.193f)
                curveTo(16.459f, 36.353f, 14.584f, 38.069f, 11.086f, 39.677f)
                lineTo(10.995f, 39.72f)
                lineTo(10.903f, 39.677f)
                curveTo(7.401f, 38.069f, 5.522f, 36.348f, 4.567f, 35.184f)
                curveTo(3.961f, 34.45f, 3.629f, 33.498f, 3.629f, 32.503f)
                verticalLineTo(26.346f)
                lineTo(3.826f, 26.324f)
                curveTo(6.891f, 25.968f, 9.338f, 24.239f, 10.851f, 22.853f)
                lineTo(10.999f, 22.718f)
                lineTo(11.147f, 22.853f)
                curveTo(12.66f, 24.239f, 15.107f, 25.968f, 18.173f, 26.324f)
                lineTo(18.369f, 26.346f)
                verticalLineTo(32.503f)
                horizontalLineTo(18.364f)
                close()
            }
        }.build()
    }

    val Calculator: ImageVector by lazy {
        ImageVector.Builder(
            name = "Calculator",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF1f1f1f)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(320f, 720f)
                horizontalLineToRelative(60f)
                verticalLineToRelative(-80f)
                horizontalLineToRelative(80f)
                verticalLineToRelative(-60f)
                horizontalLineToRelative(-80f)
                verticalLineToRelative(-80f)
                horizontalLineToRelative(-60f)
                verticalLineToRelative(80f)
                horizontalLineToRelative(-80f)
                verticalLineToRelative(60f)
                horizontalLineToRelative(80f)
                verticalLineToRelative(80f)
                close()
                moveTo(520f, 690f)
                horizontalLineToRelative(200f)
                verticalLineToRelative(-60f)
                lineTo(520f, 630f)
                verticalLineToRelative(60f)
                close()
                moveTo(520f, 590f)
                horizontalLineToRelative(200f)
                verticalLineToRelative(-60f)
                lineTo(520f, 530f)
                verticalLineToRelative(60f)
                close()
                moveTo(564f, 438f)
                lineTo(620f, 382f)
                lineTo(676f, 438f)
                lineTo(718f, 396f)
                lineTo(662f, 338f)
                lineTo(718f, 282f)
                lineTo(676f, 240f)
                lineTo(620f, 296f)
                lineTo(564f, 240f)
                lineTo(522f, 282f)
                lineTo(578f, 338f)
                lineTo(522f, 396f)
                lineTo(564f, 438f)
                close()
                moveTo(250f, 368f)
                horizontalLineToRelative(200f)
                verticalLineToRelative(-60f)
                lineTo(250f, 308f)
                verticalLineToRelative(60f)
                close()
                moveTo(200f, 840f)
                quadToRelative(-33f, 0f, -56.5f, -23.5f)
                reflectiveQuadTo(120f, 760f)
                verticalLineToRelative(-560f)
                quadToRelative(0f, -33f, 23.5f, -56.5f)
                reflectiveQuadTo(200f, 120f)
                horizontalLineToRelative(560f)
                quadToRelative(33f, 0f, 56.5f, 23.5f)
                reflectiveQuadTo(840f, 200f)
                verticalLineToRelative(560f)
                quadToRelative(0f, 33f, -23.5f, 56.5f)
                reflectiveQuadTo(760f, 840f)
                lineTo(200f, 840f)
                close()
                moveTo(200f, 760f)
                horizontalLineToRelative(560f)
                verticalLineToRelative(-560f)
                lineTo(200f, 200f)
                verticalLineToRelative(560f)
                close()
                moveTo(200f, 200f)
                verticalLineToRelative(560f)
                verticalLineToRelative(-560f)
                close()
            }
        }.build()
    }

    val Backspace: ImageVector by lazy {
        ImageVector.Builder(
            name = "Backspace",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF1f1f1f)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(456f, 640f)
                lineToRelative(104f, -104f)
                lineToRelative(104f, 104f)
                lineToRelative(56f, -56f)
                lineToRelative(-104f, -104f)
                lineToRelative(104f, -104f)
                lineToRelative(-56f, -56f)
                lineToRelative(-104f, 104f)
                lineToRelative(-104f, -104f)
                lineToRelative(-56f, 56f)
                lineToRelative(104f, 104f)
                lineToRelative(-104f, 104f)
                lineToRelative(56f, 56f)
                close()
                moveTo(360f, 800f)
                quadToRelative(-19f, 0f, -36f, -8.5f)
                reflectiveQuadTo(296f, 768f)
                lineTo(80f, 480f)
                lineToRelative(216f, -288f)
                quadToRelative(11f, -15f, 28f, -23.5f)
                reflectiveQuadToRelative(36f, -8.5f)
                horizontalLineToRelative(440f)
                quadToRelative(33f, 0f, 56.5f, 23.5f)
                reflectiveQuadTo(880f, 240f)
                verticalLineToRelative(480f)
                quadToRelative(0f, 33f, -23.5f, 56.5f)
                reflectiveQuadTo(800f, 800f)
                lineTo(360f, 800f)
                close()
                moveTo(180f, 480f)
                lineToRelative(180f, 240f)
                horizontalLineToRelative(440f)
                verticalLineToRelative(-480f)
                lineTo(360f, 240f)
                lineTo(180f, 480f)
                close()
                moveTo(580f, 480f)
                close()
            }
        }.build()
    }

    val Equals: ImageVector by lazy {
        ImageVector.Builder(
            name = "Equals",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFFFFFF)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(160f, 680f)
                lineTo(160f, 560f)
                lineTo(800f, 560f)
                lineTo(800f, 680f)
                lineTo(160f, 680f)
                close()
                moveTo(160f, 400f)
                lineTo(160f, 280f)
                lineTo(800f, 280f)
                lineTo(800f, 400f)
                lineTo(160f, 400f)
                close()
            }
        }.build()
    }

    val Remove: ImageVector by lazy {
        ImageVector.Builder(
            name = "Remove",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF1f1f1f)),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(200f, 520f)
                verticalLineToRelative(-80f)
                horizontalLineToRelative(560f)
                verticalLineToRelative(80f)
                lineTo(200f, 520f)
                close()
            }
        }.build()
    }

    val PreAuthCancel: ImageVector by lazy {
        ImageVector.Builder(
            name = "PreAuthCancel",
            defaultWidth = 44.dp,
            defaultHeight = 45.dp,
            viewportWidth = 44f,
            viewportHeight = 45f
        ).apply {
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(29.987f, 44.047f); horizontalLineTo(36.412f); curveTo(40.599f, 44.047f, 44.004f, 40.643f, 44.004f, 36.459f)
                verticalLineTo(7.635f); curveTo(44.004f, 3.452f, 40.599f, 0.047f, 36.412f, 0.047f); horizontalLineTo(10.415f)
                curveTo(6.227f, 0.047f, 2.823f, 3.452f, 2.823f, 7.635f); verticalLineTo(13.392f)
                curveTo(2.823f, 14.246f, 3.52f, 14.944f, 4.374f, 14.944f); curveTo(5.228f, 14.944f, 5.925f, 14.246f, 5.925f, 13.392f)
                verticalLineTo(7.635f); curveTo(5.925f, 5.163f, 7.939f, 3.149f, 10.411f, 3.149f); horizontalLineTo(36.404f)
                curveTo(38.877f, 3.149f, 40.89f, 5.163f, 40.89f, 7.635f); verticalLineTo(36.459f)
                curveTo(40.89f, 38.931f, 38.877f, 40.945f, 36.404f, 40.945f); horizontalLineTo(29.98f)
                curveTo(29.122f, 40.945f, 28.428f, 41.642f, 28.428f, 42.496f); curveTo(28.428f, 43.35f, 29.126f, 44.047f, 29.98f, 44.047f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.044f, 9.958f); horizontalLineTo(12.782f); curveTo(11.925f, 9.958f, 11.231f, 10.656f, 11.231f, 11.509f)
                curveTo(11.231f, 12.363f, 11.929f, 13.061f, 12.782f, 13.061f); horizontalLineTo(34.044f)
                curveTo(34.902f, 13.061f, 35.595f, 12.363f, 35.595f, 11.509f); curveTo(35.595f, 10.656f, 34.898f, 9.958f, 34.044f, 9.958f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.044f, 19.828f); horizontalLineTo(31.072f); curveTo(30.215f, 19.828f, 29.521f, 20.526f, 29.521f, 21.38f)
                curveTo(29.521f, 22.233f, 30.218f, 22.931f, 31.072f, 22.931f); horizontalLineTo(34.044f)
                curveTo(34.902f, 22.931f, 35.595f, 22.233f, 35.595f, 21.38f); curveTo(35.595f, 20.526f, 34.898f, 19.828f, 34.044f, 19.828f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.044f, 29.699f); horizontalLineTo(31.072f); curveTo(30.215f, 29.699f, 29.521f, 30.396f, 29.521f, 31.25f)
                curveTo(29.521f, 32.104f, 30.218f, 32.801f, 31.072f, 32.801f); horizontalLineTo(34.044f)
                curveTo(34.902f, 32.801f, 35.595f, 32.104f, 35.595f, 31.25f); curveTo(35.595f, 30.396f, 34.898f, 29.699f, 34.044f, 29.699f); close()
            }
            path(fill = SolidColor(Color(0xFF00A26D))) {
                moveTo(13.386f, 43.831f); curveTo(6.007f, 43.831f, 0f, 37.82f, 0f, 30.433f); curveTo(0f, 23.046f, 6.007f, 17.036f, 13.386f, 17.036f)
                curveTo(20.766f, 17.036f, 26.773f, 23.046f, 26.773f, 30.433f); curveTo(26.773f, 37.82f, 20.766f, 43.831f, 13.386f, 43.831f)
                close(); moveTo(13.386f, 20.022f); curveTo(7.648f, 20.022f, 2.983f, 24.695f, 2.983f, 30.433f)
                curveTo(2.983f, 36.172f, 7.652f, 40.844f, 13.386f, 40.844f); curveTo(19.121f, 40.844f, 23.79f, 36.172f, 23.79f, 30.433f)
                curveTo(23.79f, 24.695f, 19.121f, 20.022f, 13.386f, 20.022f); close()
            }
            path(fill = SolidColor(Color(0xFF00A26D))) {
                moveTo(15.448f, 30.433f); lineTo(17.85f, 27.916f); curveTo(18.42f, 27.32f, 18.398f, 26.376f, 17.801f, 25.806f)
                curveTo(17.205f, 25.235f, 16.261f, 25.257f, 15.691f, 25.854f); lineTo(13.383f, 28.27f); lineTo(11.075f, 25.854f)
                curveTo(10.504f, 25.257f, 9.561f, 25.235f, 8.964f, 25.806f); curveTo(8.367f, 26.376f, 8.345f, 27.32f, 8.916f, 27.916f)
                lineTo(11.317f, 30.433f); lineTo(8.916f, 32.95f); curveTo(8.345f, 33.547f, 8.367f, 34.49f, 8.964f, 35.061f)
                curveTo(9.251f, 35.336f, 9.624f, 35.474f, 9.993f, 35.474f); curveTo(10.385f, 35.474f, 10.78f, 35.322f, 11.071f, 35.012f)
                lineTo(13.379f, 32.596f); lineTo(15.687f, 35.012f); curveTo(15.982f, 35.318f, 16.373f, 35.474f, 16.765f, 35.474f)
                curveTo(17.134f, 35.474f, 17.507f, 35.336f, 17.794f, 35.061f); curveTo(18.39f, 34.49f, 18.413f, 33.547f, 17.842f, 32.95f); close()
            }
        }.build()
    }

    val PreAuthComplete: ImageVector by lazy {
        ImageVector.Builder(
            name = "PreAuthComplete",
            defaultWidth = 44.dp,
            defaultHeight = 45.dp,
            viewportWidth = 44f,
            viewportHeight = 45f
        ).apply {
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(29.987f, 44.047f); horizontalLineTo(36.412f); curveTo(40.599f, 44.047f, 44.004f, 40.643f, 44.004f, 36.459f)
                verticalLineTo(7.635f); curveTo(44.004f, 3.452f, 40.599f, 0.047f, 36.412f, 0.047f); horizontalLineTo(10.415f)
                curveTo(6.227f, 0.047f, 2.823f, 3.452f, 2.823f, 7.635f); verticalLineTo(13.392f)
                curveTo(2.823f, 14.246f, 3.52f, 14.944f, 4.374f, 14.944f); curveTo(5.228f, 14.944f, 5.925f, 14.246f, 5.925f, 13.392f)
                verticalLineTo(7.635f); curveTo(5.925f, 5.163f, 7.939f, 3.149f, 10.411f, 3.149f); horizontalLineTo(36.404f)
                curveTo(38.877f, 3.149f, 40.89f, 5.163f, 40.89f, 7.635f); verticalLineTo(36.459f)
                curveTo(40.89f, 38.931f, 38.877f, 40.945f, 36.404f, 40.945f); horizontalLineTo(29.98f)
                curveTo(29.122f, 40.945f, 28.428f, 41.642f, 28.428f, 42.496f); curveTo(28.428f, 43.35f, 29.126f, 44.047f, 29.98f, 44.047f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.044f, 9.958f); horizontalLineTo(12.782f); curveTo(11.925f, 9.958f, 11.231f, 10.656f, 11.231f, 11.509f)
                curveTo(11.231f, 12.363f, 11.929f, 13.061f, 12.782f, 13.061f); horizontalLineTo(34.044f)
                curveTo(34.902f, 13.061f, 35.595f, 12.363f, 35.595f, 11.509f); curveTo(35.595f, 10.656f, 34.898f, 9.958f, 34.044f, 9.958f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.044f, 19.828f); horizontalLineTo(31.072f); curveTo(30.215f, 19.828f, 29.521f, 20.526f, 29.521f, 21.38f)
                curveTo(29.521f, 22.233f, 30.218f, 22.931f, 31.072f, 22.931f); horizontalLineTo(34.044f)
                curveTo(34.902f, 22.931f, 35.595f, 22.233f, 35.595f, 21.38f); curveTo(35.595f, 20.526f, 34.898f, 19.828f, 34.044f, 19.828f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.044f, 29.699f); horizontalLineTo(31.072f); curveTo(30.215f, 29.699f, 29.521f, 30.396f, 29.521f, 31.25f)
                curveTo(29.521f, 32.104f, 30.218f, 32.801f, 31.072f, 32.801f); horizontalLineTo(34.044f)
                curveTo(34.902f, 32.801f, 35.595f, 32.104f, 35.595f, 31.25f); curveTo(35.595f, 30.396f, 34.898f, 29.699f, 34.044f, 29.699f); close()
            }
            path(fill = SolidColor(Color(0xFF00A26D))) {
                moveTo(13.386f, 43.831f); curveTo(6.007f, 43.831f, 0f, 37.82f, 0f, 30.433f); curveTo(0f, 23.046f, 6.007f, 17.036f, 13.386f, 17.036f)
                curveTo(20.766f, 17.036f, 26.773f, 23.046f, 26.773f, 30.433f); curveTo(26.773f, 37.82f, 20.766f, 43.831f, 13.386f, 43.831f)
                close(); moveTo(13.386f, 20.022f); curveTo(7.648f, 20.022f, 2.983f, 24.695f, 2.983f, 30.433f)
                curveTo(2.983f, 36.172f, 7.652f, 40.844f, 13.386f, 40.844f); curveTo(19.121f, 40.844f, 23.79f, 36.172f, 23.79f, 30.433f)
                curveTo(23.79f, 24.695f, 19.121f, 20.022f, 13.386f, 20.022f); close()
            }
            path(fill = SolidColor(Color(0xFF00A26D))) {
                moveTo(18.29f, 26.354f); curveTo(17.53f, 25.821f, 16.478f, 25.999f, 15.942f, 26.759f); lineTo(12.912f, 31.036f)
                lineTo(10.655f, 29.453f); curveTo(9.896f, 28.92f, 8.847f, 29.102f, 8.307f, 29.858f); curveTo(7.772f, 30.613f, 7.955f, 31.66f, 8.71f, 32.192f)
                lineTo(12.344f, 34.745f); curveTo(12.706f, 35f, 13.132f, 35.086f, 13.539f, 35.032f); curveTo(13.562f, 35.032f, 13.58f, 35.032f, 13.603f, 35.027f)
                curveTo(13.626f, 35.027f, 13.644f, 35.013f, 13.663f, 35.009f); curveTo(14.065f, 34.922f, 14.436f, 34.699f, 14.693f, 34.34f)
                lineTo(18.693f, 28.693f); curveTo(19.228f, 27.937f, 19.045f, 26.891f, 18.285f, 26.358f); close()
            }
        }.build()
    }

    val PreAuthQuery: ImageVector by lazy {
        ImageVector.Builder(
            name = "PreAuthQuery",
            defaultWidth = 44.dp,
            defaultHeight = 45.dp,
            viewportWidth = 44f,
            viewportHeight = 45f
        ).apply {
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(24.599f, 44.047f); horizontalLineTo(36.412f); curveTo(40.596f, 44.047f, 44f, 40.643f, 44f, 36.459f)
                verticalLineTo(7.635f); curveTo(44f, 3.452f, 40.596f, 0.047f, 36.412f, 0.047f); horizontalLineTo(10.422f)
                curveTo(6.238f, 0.047f, 2.834f, 3.452f, 2.834f, 7.635f); verticalLineTo(17.834f)
                curveTo(2.834f, 18.688f, 3.531f, 19.385f, 4.385f, 19.385f); curveTo(5.239f, 19.385f, 5.936f, 18.688f, 5.936f, 17.834f)
                verticalLineTo(7.635f); curveTo(5.936f, 5.163f, 7.95f, 3.149f, 10.422f, 3.149f); horizontalLineTo(36.408f)
                curveTo(38.88f, 3.149f, 40.894f, 5.163f, 40.894f, 7.635f); verticalLineTo(36.459f)
                curveTo(40.894f, 38.931f, 38.88f, 40.945f, 36.408f, 40.945f); horizontalLineTo(24.595f)
                curveTo(23.741f, 40.945f, 23.044f, 41.642f, 23.044f, 42.496f); curveTo(23.044f, 43.35f, 23.741f, 44.047f, 24.595f, 44.047f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.048f, 11.841f); horizontalLineTo(12.79f); curveTo(11.936f, 11.841f, 11.239f, 12.539f, 11.239f, 13.392f)
                curveTo(11.239f, 14.246f, 11.936f, 14.944f, 12.79f, 14.944f); horizontalLineTo(34.048f)
                curveTo(34.902f, 14.944f, 35.599f, 14.246f, 35.599f, 13.392f); curveTo(35.599f, 12.539f, 34.902f, 11.841f, 34.048f, 11.841f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.048f, 20.772f); horizontalLineTo(26.557f); curveTo(25.703f, 20.772f, 25.005f, 21.469f, 25.005f, 22.323f)
                curveTo(25.005f, 23.177f, 25.703f, 23.874f, 26.557f, 23.874f); horizontalLineTo(34.048f)
                curveTo(34.902f, 23.874f, 35.599f, 23.177f, 35.599f, 22.323f); curveTo(35.599f, 21.469f, 34.902f, 20.772f, 34.048f, 20.772f); close()
            }
            path(fill = SolidColor(Color(0xFF024042))) {
                moveTo(34.048f, 29.699f); horizontalLineTo(26.557f); curveTo(25.703f, 29.699f, 25.005f, 30.396f, 25.005f, 31.25f)
                curveTo(25.005f, 32.104f, 25.703f, 32.801f, 26.557f, 32.801f); horizontalLineTo(34.048f)
                curveTo(34.902f, 32.801f, 35.599f, 32.104f, 35.599f, 31.25f); curveTo(35.599f, 30.396f, 34.902f, 29.699f, 34.048f, 29.699f); close()
            }
            path(fill = SolidColor(Color(0xFF00A26D))) {
                moveTo(1.464f, 38.594f); lineTo(6.539f, 34.013f); curveTo(5.49f, 32.567f, 4.871f, 30.807f, 4.871f, 28.905f)
                curveTo(4.871f, 24.02f, 8.937f, 20.047f, 13.936f, 20.047f); curveTo(18.934f, 20.047f, 23f, 24.02f, 23f, 28.905f)
                curveTo(23f, 33.79f, 18.934f, 37.763f, 13.936f, 37.763f); curveTo(11.928f, 37.763f, 10.069f, 37.12f, 8.564f, 36.035f)
                lineTo(3.428f, 40.672f); curveTo(3.15f, 40.923f, 2.799f, 41.047f, 2.448f, 41.047f); curveTo(2.057f, 41.047f, 1.67f, 40.895f, 1.385f, 40.591f)
                curveTo(0.842f, 40.019f, 0.878f, 39.124f, 1.464f, 38.594f); close(); moveTo(20.103f, 28.905f)
                curveTo(20.103f, 25.579f, 17.336f, 22.875f, 13.932f, 22.875f); curveTo(10.528f, 22.875f, 7.761f, 25.579f, 7.761f, 28.905f)
                curveTo(7.761f, 32.231f, 10.528f, 34.936f, 13.932f, 34.936f); curveTo(17.336f, 34.936f, 20.103f, 32.231f, 20.103f, 28.905f); close()
            }
        }.build()
    }

    // Note: Partial, TopUp, and Extension icons use stroke paths which require more complex setup
    // For simplicity, these can reference R.drawable or be converted manually
    // Adding simplified versions for now
}


