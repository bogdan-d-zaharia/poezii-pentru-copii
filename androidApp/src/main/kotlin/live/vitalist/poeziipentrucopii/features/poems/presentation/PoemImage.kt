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
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemImages

@Composable
fun PoemImage(
    imageKey: String?,
    modifier: Modifier = Modifier,
) {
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
    PoemImages.CHILDREN_IN_WINTER_COATS -> R.drawable.winter
    PoemImages.MOTHER_HOLDING_BABY -> R.drawable.mother_child
    PoemImages.CHEERFUL_GRAY_RABBIT -> R.drawable.rabbit
    PoemImages.SNOWBALL_FIGHT_WITH_SNOWMAN -> R.drawable.snowman
    PoemImages.SPRING_FLOWER_WREATH -> R.drawable.spring_flowers
    PoemImages.COLORFUL_SCHOOL_WREATH -> R.drawable.school
    PoemImages.GIRL_BUILDING_SANDCASTLE -> R.drawable.summer
    PoemImages.WINTER_CARTOON_SNOWMAN -> R.drawable.winter_cartoon_snowman
    PoemImages.CHILDREN_LEARNING -> R.drawable.learning_children
    PoemImages.CHILDREN_FEEDING_BIRDS -> R.drawable.children_feeding_birds
    PoemImages.BACK_TO_SCHOOL_BOARD -> R.drawable.back_to_school
    PoemImages.CALM_TEACHER_IN_CLASSROOM -> R.drawable.calm_teacher_classroom
    PoemImages.FRESH_RED_APPLE -> R.drawable.red_apple
    PoemImages.RED_ROSE_DRAWING -> R.drawable.red_rose
    PoemImages.EASTER_BUNNY -> R.drawable.easter_bunny
    PoemImages.GIRL_PLAYING_GUITAR -> R.drawable.girl_playing_guitar
    PoemImages.CHILDREN_WITH_BUTTERFLIES -> R.drawable.children_with_butterflies
    PoemImages.CHILDREN_SINGING_CAROLS -> R.drawable.children_singing_carols
    PoemImages.MOTHER_DAY_PORTRAIT -> R.drawable.mother_day
    PoemImages.MOTHER_AND_CHILD_BAKING -> R.drawable.mother_and_child_baking
    PoemImages.MOTHER_WITH_NEWBORN -> R.drawable.mother_with_newborn
    PoemImages.FAMILY_STANDING_TOGETHER -> R.drawable.family_together
    PoemImages.CHILDREN_SKIING -> R.drawable.skiers
    PoemImages.WINTER_SNOW_GLOBE -> R.drawable.snow_globe
    PoemImages.FAIRY_TALE_WINTER_HOUSE -> R.drawable.witch_house
    PoemImages.TOY_SANTA_WITH_GIFT -> R.drawable.gentle_santa_claus
    PoemImages.SANTA_VISITING_CHILD -> R.drawable.santa_with_child
    PoemImages.CLASSIC_SANTA_CLAUS -> R.drawable.classic_santa_claus
    PoemImages.YOUNG_SPOTTED_GOAT -> R.drawable.young_goat
    PoemImages.SINGLE_SNOWDROP_BLOOM -> R.drawable.snowdrop_in_spring
    PoemImages.SNOWDROP_CLUSTER -> R.drawable.snowdrop_through_snow
    PoemImages.DANDELIONS_IN_BREEZE -> R.drawable.dandelion_in_breeze
    PoemImages.BROWN_CRICKET_ON_LEAF -> R.drawable.cricket_on_leaf
    PoemImages.GOLDEN_AUTUMN_CARPET -> R.drawable.golden_autumn_leaves
    PoemImages.DECORATED_FIR_TREE -> R.drawable.decorated_fir_tree
    PoemImages.CHILD_IN_PRAYER -> R.drawable.child_in_prayer
    PoemImages.BROWN_TEDDY_BEAR -> R.drawable.brown_teddy_bear
    PoemImages.SMILING_BOY_PORTRAIT -> R.drawable.smiling_child_portrait
    PoemImages.TODDLER_BRUSHING_TEETH -> R.drawable.child_with_toothbrush
    PoemImages.WORKING_OXEN -> R.drawable.oxen_with_yoke
    PoemImages.STORK_IN_NEST -> R.drawable.stork_in_nest
    PoemImages.NATIVITY_SCENE -> R.drawable.nativity_scene
    PoemImages.CHEERFUL_CHRISTMAS_ELF -> R.drawable.cheerful_christmas_elf
    PoemImages.SHADY_GREEN_TREE -> R.drawable.shady_green_tree
    PoemImages.VINTAGE_CAROL_SINGERS -> R.drawable.vintage_carol_singers
    else -> null
}
