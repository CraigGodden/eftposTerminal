# Purchase Plugin - Embedded Icons

This package contains embedded icon resources as Jetpack Compose `ImageVector` objects, eliminating the need for users to reference `R.drawable` resources directly.

## Usage

Instead of using drawable resource IDs:
```kotlin
// OLD approach - requires R.drawable references
Icon(
    painter = painterResource(id = R.drawable.linkly_purchase_icon),
    contentDescription = "Purchase"
)
```

You can now use the embedded `ImageVector` directly:
```kotlin
// NEW approach - no R.drawable needed
import com.linkly.payment.plugin.purchase.ui.icons.PurchaseIcons

Icon(
    imageVector = PurchaseIcons.Purchase,
    contentDescription = "Purchase"
)
```

## Available Icons

The `PurchaseIcons` object provides the following embedded icons:

### Transaction Icons
- `PurchaseIcons.Purchase` - Purchase transaction icon
- `PurchaseIcons.Refund` - Refund transaction icon
- `PurchaseIcons.CashOut` - Cash out transaction icon
- `PurchaseIcons.Moto` - Mail Order/Telephone Order icon

### Pre-Auth Icons
- `PurchaseIcons.PreAuth` - Pre-authorization icon
- `PurchaseIcons.PreAuthCancel` - Pre-auth cancellation icon
- `PurchaseIcons.PreAuthComplete` - Pre-auth completion icon
- `PurchaseIcons.PreAuthQuery` - Pre-auth enquiry icon

### Keypad Icons
- `PurchaseIcons.Calculator` - Calculator icon
- `PurchaseIcons.Backspace` - Backspace/delete icon
- `PurchaseIcons.Equals` - Equals sign icon
- `PurchaseIcons.Remove` - Remove/subtract icon

## Benefits

1. **No Resource Dependencies**: Icons are embedded in code, no need to manage XML drawable files
2. **Portable**: Can be copied to other projects without resource file dependencies
3. **Type-Safe**: Compile-time checking instead of runtime resource resolution
4. **Easy Distribution**: Single Kotlin file contains all icon data
5. **Compose-Native**: Uses `ImageVector` which is optimized for Jetpack Compose

## Implementation Details

Icons are lazily initialized using Kotlin's `by lazy` delegation to avoid loading all icons at startup. Each icon is only created when first accessed.

The icons are converted from Android Vector Drawable XML format to Compose `ImageVector` format using the `ImageVector.Builder` API.

## Example: Using in AppFeatureOptionId

```kotlin
sealed class AppFeaturesAndOptions(
    val id: AppFeatureOptionId,
    val title: String,
    val icon: ImageVector,  // Changed from @DrawableRes val iconRes: Int
) {
    data object Purchase : TransactionType(
        id = AppFeatureOptionId.PURCHASE,
        title = "Purchase",
        icon = PurchaseIcons.Purchase,  // Direct reference, no R.drawable needed
    )
}
```

## Migration Guide

To migrate from drawable resources to embedded icons:

1. Change field type from `@DrawableRes val iconRes: Int` to `val icon: ImageVector`
2. Update icon references from `R.drawable.icon_name` to `PurchaseIcons.IconName`
3. In Compose UI, change `Icon(painter = painterResource(id = iconRes))` to `Icon(imageVector = icon)`
4. Remove unused `@DrawableRes` import

## Adding New Icons

To add a new icon:

1. Convert the XML vector drawable to `ImageVector` format
2. Add a new lazy property to the `PurchaseIcons` object
3. Use the `ImageVector.Builder` API to construct the paths

Example:
```kotlin
val MyNewIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MyNewIcon",
        defaultWidth = 44.dp,
        defaultHeight = 44.dp,
        viewportWidth = 44f,
        viewportHeight = 44f
    ).apply {
        path(
            fill = SolidColor(Color(0xFF024042)),
            pathFillType = PathFillType.NonZero
        ) {
            // Add path commands here
            moveTo(x, y)
            lineTo(x, y)
            // ... etc
        }
    }.build()
}
```

