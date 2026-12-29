package org.ibsoft.seeing

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable internal fun SeeingSplash(lang:String,red:Boolean,onFinished:()->Unit){
 val motion=remember{ValueAnimator.areAnimatorsEnabled()}
 val reveal=remember{Animatable(if(motion).3f else 1f)}
 val zoom=remember{Animatable(1f)}
 LaunchedEffect(Unit){if(motion)reveal.animateTo(1f,tween(1000))}
 LaunchedEffect(Unit){if(motion)zoom.animateTo(1.035f,tween(4200,easing=LinearEasing))}
 LaunchedEffect(Unit){delay(if(motion)4200 else 1200);onFinished()}
 val ink=if(red)Color(0xFFFF9185) else Color.White
 BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)){
  val landscape=maxWidth>maxHeight
  Image(painterResource(R.drawable.observing_night),null,Modifier.fillMaxSize().graphicsLayer{scaleX=zoom.value;scaleY=zoom.value;alpha=reveal.value},contentScale=ContentScale.Crop,colorFilter=if(red)ColorFilter.tint(Color.Red,BlendMode.Modulate)else null)
  Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.12f),Color.Transparent,Color.Black.copy(alpha=.08f),Color.Black.copy(alpha=.78f)))))
  Column(Modifier.fillMaxWidth().padding(top=if(landscape)24.dp else maxHeight*.16f).statusBarsPadding().padding(horizontal=24.dp),horizontalAlignment=Alignment.CenterHorizontally){
   Text("S E E I N G",color=ink,style=MaterialTheme.typography.displaySmall.copy(fontSize=if(landscape)36.sp else 44.sp,fontWeight=FontWeight.Light,letterSpacing=3.sp),textAlign=TextAlign.Center)
   Spacer(Modifier.height(12.dp))
   Box(Modifier.width(42.dp).height(2.dp).background(if(red)ink else Color(0xFFFFD27A)))
   Spacer(Modifier.height(12.dp))
   Text(if(lang=="el")"Η νύχτα σας κάτω από τα άστρα." else "Your night under the stars.",color=ink.copy(alpha=.85f),style=MaterialTheme.typography.bodyMedium,textAlign=TextAlign.Center)
  }
  Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(horizontal=24.dp,vertical=18.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
   TextButton(onClick=onFinished){Text(if(lang=="el")"Έναρξη παρατήρησης →" else "Start observing →",color=if(red)ink else Color(0xFFFFD27A))}
  }
 }
}
