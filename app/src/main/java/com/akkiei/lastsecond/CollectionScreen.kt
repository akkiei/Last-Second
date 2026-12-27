package com.akkiei.lastsecond

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.akkiei.lastsecond.game.*
import kotlinx.coroutines.isActive
import kotlin.random.Random

fun stars(n: Int) = "★".repeat(n) + "☆".repeat(3-n)

@Composable
fun Lesson(r: Round, reduced: Boolean, action: () -> Unit, info: Mastery? = null, back: (() -> Unit)? = null, duel: Boolean = false) {
    val k = LocalScale.current
    val still = reduced || !ValueAnimator.areAnimatorsEnabled()
    val contact = r.trick.family == Family.CONTACT
    val end = if (contact) r.curve.zeroAtMs - 35 else r.curve.zeroAtMs
    val demo = remember(r, still) { mutableLongStateOf(if (contact && still) end else if (contact) 0L else end * 2/3) }
    LaunchedEffect(r, still) {
        if (still) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (isActive) withFrameNanos {
            demo.longValue = ((it-start)/1_000_000 % (end+800)).coerceAtMost(end)
        }
    }
    val blackout = r.trick == Trick.BLACKOUT && r.boss == null
    val heading = when {
        duel -> "DUEL  ${r.number}/5   •   HOW TO PLAY"
        back != null && r.boss != null -> "BOSS PRACTICE"
        r.boss != null -> "BOSS   •   DOUBLE POINTS"
        back != null -> "PRACTICE   •   NO RECORDS"
        r.hard -> "HARD MODE"
        else -> "HOW TO PLAY"
    }
    Poster {
        Label(heading, 19)
        Label(r.title, minOf(47, 540 / r.title.length), headline = true)
        if (r.boss != null) Label("${r.trick.title} + ${r.boss.modifier.title}", 19)
        Box(Modifier.size((294*k).dp,(226*k).dp).clip(RoundedCornerShape(26.dp))
            .background(r.foreground.copy(alpha=.09f)).border(2.dp,r.foreground,RoundedCornerShape(26.dp))) {
            ChallengeArt(r,Modifier.fillMaxSize().padding(8.dp),still,
                { r.curve.remainingUs(demo.longValue) }, { demo.longValue })
            if (contact) {
                val tap by remember(demo) { derivedStateOf { demo.longValue == end } }
                Label(if (tap) "TAP!" else "WATCH", 18, Modifier.align(Alignment.TopStart).padding(12.dp))
            }
            if (blackout && !still) {
                val cue by remember(r) {
                    derivedStateOf {
                        val left = r.curve.remainingUs(demo.longValue)
                        when {
                            left <= 40_000 -> "TAP!"
                            left <= 1_000_000 -> "ONE"
                            left <= 2_000_000 -> "TWO"
                            left <= 2_800_000 && r.hard -> "COUNT"
                            else -> "WATCH"
                        }
                    }
                }
                Label("DEMO   •   $cue", 17, Modifier.align(Alignment.TopCenter).padding(top=6.dp))
            }
        }
        val explanation = if (blackout) {
            val duration = if (r.hard) "2.8" else "2"
            "Digits disappear with $duration seconds left. Keep counting in your head. Tap just before zero."
        } else r.instruction() + (r.boss?.let { " " + it.modifier.rule } ?: "")
        Text(explanation, Modifier.fillMaxWidth(.88f), fontFamily=barlow, textAlign=TextAlign.Center,
            fontSize=(20*k).sp, lineHeight=(24*k).sp)
        if (info != null) Label("${stars(info.stars)}    ${info.attempts} tries    Best ${precision(info.bestUs)}",18)
        Button(action, Modifier.fillMaxWidth(.76f).heightIn(min=48.dp),
            colors = ButtonDefaults.buttonColors(containerColor=r.foreground,contentColor=r.backdrop)) {
            Label(if (back == null) "GOT IT!" else "PRACTICE",30,headline=true)
        }
        if (back != null) TextButton(back) { Label("BACK TO COLLECTION",17,color=r.foreground) }
    }
}

@Composable
fun Library(state: CollectionState, settings: Settings, grid: LazyGridState, practice: (Round) -> Unit, close: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf<Trick?>(null) }
    var boss by rememberSaveable { mutableStateOf<Boss?>(null) }
    fun goBack() {
        if (selected == null && boss == null) close()
        else {
            selected = null
            boss = null
        }
    }
    BackHandler { goBack() }
    val current = selected ?: boss?.main
    if (current != null) {
        val preview = remember(current,boss) { buildRound(current,1,false,Random.Default,boss) }
        SystemBars(preview.backdrop)
        BoxWithConstraints(Modifier.fillMaxSize().background(preview.backdrop).safeDrawingPadding()) {
            CompositionLocalProvider(LocalScale provides minOf(maxWidth.value/390,maxHeight.value/800,1.5f),
                LocalContentColor provides preview.foreground) {
                Lesson(preview, settings.reduced, { practice(preview) },
                    if (boss == null) state.records[current] ?: Mastery() else null, ::goBack)
            }
        }
        return
    }
    SystemBars(yellow)
    Column(Modifier.fillMaxSize().background(yellow).safeDrawingPadding().padding(horizontal=16.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("CHALLENGES",Modifier.weight(1f),fontFamily=anton,fontSize=31.sp,color=ink)
            TextButton(close) { Text("HOME",fontFamily=barlow) }
        }
        Text("${state.discovered}/${Trick.challenges.size} discovered   •   ${state.stars}/${Trick.maxStars} stars", fontFamily=barlow,fontSize=20.sp)
        Text("Try any challenge. Earn stars in a real run for Good, Amazing and Perfect.",fontSize=14.sp)
        LazyVerticalGrid(GridCells.Adaptive(140.dp),Modifier.fillMaxSize(),state=grid,
            horizontalArrangement=Arrangement.spacedBy(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp),
            contentPadding=PaddingValues(vertical=14.dp)) {
            if (settings.jumpScares) item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedButton(onClick = {
                    practice(JumpScares().schedule(Round(1, Trick.PLAIN, TimeCurve(4000))))
                }) { Text("Practice jump scare • Ignore the scare", color = ink, fontFamily = barlow) }
            }
            for (family in Family.entries.drop(1).sortedBy { it != Family.CONTACT }) {
                item(span={ GridItemSpan(maxLineSpan) }) {
                    Text(family.name, fontFamily=barlow, fontSize=18.sp)
                }
                items(Trick.challenges.filter { it.family == family }, key={ it.name }) { t ->
                    val record = state.records[t]
                    Surface(onClick={ selected=t }, color=if(record == null) Color(0xffffe898) else Color.White,
                        shape=RoundedCornerShape(18.dp),border=BorderStroke(2.dp,ink)) {
                        Column(Modifier.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(t.icon, fontSize=24.sp,color=ink)
                            Text(t.title, fontSize=17.sp,fontFamily=barlow,textAlign=TextAlign.Center)
                            Text(if(record == null) "Preview" else stars(record.stars),fontFamily=barlow)
                        }
                    }
                }
            }
            item(span={ GridItemSpan(maxLineSpan) }) {
                Text("BOSS PRACTICE",fontFamily=barlow,fontSize=18.sp)
            }
            items(Boss.entries.toList(),key={ it.name }) { pair ->
                val available = pair.main in state.records && pair.modifier in state.records
                Surface(onClick={ boss=pair },enabled=available,color=if (available) ink else Color(0xffffe898),
                    shape=RoundedCornerShape(18.dp),border=BorderStroke(2.dp,ink)) {
                    Column(Modifier.padding(10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        val fg = if (available) Color.White else ink
                        Text(pair.title,fontSize=17.sp,fontFamily=barlow,color=fg,textAlign=TextAlign.Center)
                        Text(if (available) "Practice" else "Discover both",color=fg,fontSize=13.sp)
                        Text("${pair.main.title} + ${pair.modifier.title}",color=fg,fontSize=12.sp,textAlign=TextAlign.Center)
                    }
                }
            }
        }
    }
}
