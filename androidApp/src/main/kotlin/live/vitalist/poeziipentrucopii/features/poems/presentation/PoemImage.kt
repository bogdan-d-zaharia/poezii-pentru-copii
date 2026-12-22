package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import live.vitalist.poeziipentrucopii.features.poems.data.poemMediaFile
import live.vitalist.poeziipentrucopii.R

@Composable
fun PoemImage(
    imageKey: String?,
    modifier: Modifier = Modifier,
) {
    if (imageKey != null && imageKey.length == 64) {
        AsyncImage(
            model = LocalContext.current.poemMediaFile(imageKey),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize(),
        )
        return
    }
    val resId = resolvePoemDrawable(imageKey)
    if (resId == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        return
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize(),
    )
}

@DrawableRes
private fun resolvePoemDrawable(key: String?): Int? = when (key) {
    "winter" -> R.drawable.winter
    "mother_child" -> R.drawable.mother_child
    "rabbit" -> R.drawable.rabbit
    "snowman" -> R.drawable.snowman
    "spring_flowers" -> R.drawable.spring_flowers
    "school" -> R.drawable.school
    "summer" -> R.drawable.summer
    "winter_cartoon_snowman" -> R.drawable.winter_cartoon_snowman
    "learning_children" -> R.drawable.learning_children
    "children_feeding_birds" -> R.drawable.children_feeding_birds
    "back_to_school" -> R.drawable.back_to_school
    "calm_teacher_classroom" -> R.drawable.calm_teacher_classroom
    "red_apple" -> R.drawable.red_apple
    "red_rose" -> R.drawable.red_rose
    "easter_bunny" -> R.drawable.easter_bunny
    "girl_playing_guitar" -> R.drawable.girl_playing_guitar
    "children_with_butterflies" -> R.drawable.children_with_butterflies
    "children_singing_carols" -> R.drawable.children_singing_carols
    "mother_day" -> R.drawable.mother_day
    "mother_and_child_baking" -> R.drawable.mother_and_child_baking
    "mother_with_newborn" -> R.drawable.mother_with_newborn
    "family_together" -> R.drawable.family_together
    "skiers" -> R.drawable.skiers
    "snow_globe" -> R.drawable.snow_globe
    "witch_house" -> R.drawable.witch_house
    "gentle_santa_claus" -> R.drawable.gentle_santa_claus
    "santa_with_child" -> R.drawable.santa_with_child
    "classic_santa_claus" -> R.drawable.classic_santa_claus
    "young_goat" -> R.drawable.young_goat
    "snowdrop_in_spring" -> R.drawable.snowdrop_in_spring
    "snowdrop_through_snow" -> R.drawable.snowdrop_through_snow
    "dandelion_in_breeze" -> R.drawable.dandelion_in_breeze
    "cricket_on_leaf" -> R.drawable.cricket_on_leaf
    "golden_autumn_leaves" -> R.drawable.golden_autumn_leaves
    "decorated_fir_tree" -> R.drawable.decorated_fir_tree
    "child_in_prayer" -> R.drawable.child_in_prayer
    "brown_teddy_bear" -> R.drawable.brown_teddy_bear
    "smiling_child_portrait" -> R.drawable.smiling_child_portrait
    "child_with_toothbrush" -> R.drawable.child_with_toothbrush
    "oxen_with_yoke" -> R.drawable.oxen_with_yoke
    "stork_in_nest" -> R.drawable.stork_in_nest
    "nativity_scene" -> R.drawable.nativity_scene
    "cheerful_christmas_elf" -> R.drawable.cheerful_christmas_elf
    "shady_green_tree" -> R.drawable.shady_green_tree
    "vintage_carol_singers" -> R.drawable.vintage_carol_singers
    else -> null
}
