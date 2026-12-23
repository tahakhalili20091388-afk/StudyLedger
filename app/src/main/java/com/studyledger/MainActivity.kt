package com.studyledger
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter

private val ink=Color(0xFF19253B); private val violet=Color(0xFF6558D3); private val mint=Color(0xFF18A889); private val muted=Color(0xFF818CA0); private val paper=Color(0xFFF3F5FA)
private val subjects=listOf("زیست‌شناسی","شیمی","فیزیک","ریاضی","زمین‌شناسی","عمومی")
private val fmt=DateTimeFormatter.ISO_LOCAL_DATE
data class StudyRecord(val id:Long,val subject:String,val minutes:Int,val tests:Int,val date:String)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{StudyLedgerApp()}}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun StudyLedgerApp(){
 val ctx=androidx.compose.ui.platform.LocalContext.current
 val prefs=remember{ctx.getSharedPreferences("study_ledger",0)}
 val today=LocalDate.now(); val todayKey=today.format(fmt)
 val records=remember{mutableStateListOf<StudyRecord>().apply{val a=JSONArray(prefs.getString("records","[]"));for(i in 0 until a.length()){val o=a.getJSONObject(i);add(StudyRecord(o.optLong("id",i.toLong()),o.getString("subject"),o.getInt("minutes"),o.getInt("tests"),o.optString("date",todayKey)))}}}
 fun save(){val a=JSONArray();records.forEach{a.put(JSONObject().put("id",it.id).put("subject",it.subject).put("minutes",it.minutes).put("tests",it.tests).put("date",it.date))};prefs.edit().putString("records",a.toString()).apply()}
 var tab by rememberSaveable{mutableIntStateOf(0)};var subject by rememberSaveable{mutableStateOf(subjects[0])};var mins by rememberSaveable{mutableStateOf("70")};var tests by rememberSaveable{mutableStateOf("0")}
 var edit by remember{mutableIntStateOf(-1)};var em by remember{mutableStateOf("")};var et by remember{mutableStateOf("")};var es by remember{mutableStateOf(subjects[0])}
 val ws=today.with(DayOfWeek.MONDAY);val ps=ws.minusDays(7)
 val todayRows=records.filter{it.date==todayKey};val yesterday=records.filter{it.date==today.minusDays(1).format(fmt)}
 val week=records.filter{val d=runCatching{LocalDate.parse(it.date)}.getOrNull();d!=null&&!d.isBefore(ws)&&!d.isAfter(today)}
 val prev=records.filter{val d=runCatching{LocalDate.parse(it.date)}.getOrNull();d!=null&&!d.isBefore(ps)&&d.isBefore(ws)}
 MaterialTheme(colorScheme=lightColorScheme(primary=violet,secondary=mint,background=paper,surface=Color.White,onSurface=ink)){
 Scaffold(containerColor=paper,bottomBar={NavigationBar(containerColor=Color.White){NavigationBarItem(tab==0,{tab=0},{Icon(Icons.Rounded.Dashboard,null)},label={Text("خانه")});NavigationBarItem(tab==1,{tab=1},{Icon(Icons.Rounded.AddCircle,null)},label={Text("ثبت")});NavigationBarItem(tab==2,{tab=2},{Icon(Icons.Rounded.Insights,null)},label={Text("تحلیل")});NavigationBarItem(tab==3,{tab=3},{Icon(Icons.Rounded.History,null)},label={Text("سوابق")})}}){p->
 when(tab){
  0->LazyColumn(Modifier.fillMaxSize().padding(p).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
   item{Header("STUDYLEDGER  •  داشبورد","نمای کلی عملکرد")}
   item{Card(colors=CardDefaults.cardColors(containerColor=ink),shape=RoundedCornerShape(26.dp)){Column(Modifier.padding(20.dp)){Text("مطالعه امروز",color=Color.LightGray);Text(hours(todayRows.sumOf{it.minutes}),fontSize=30.sp,color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.height(12.dp));Row(horizontalArrangement=Arrangement.spacedBy(24.dp)){DarkStat("تست امروز",todayRows.sumOf{it.tests}.toString());DarkStat("جلسه امروز",todayRows.size.toString());DarkStat("کل مطالعه",hours(records.sumOf{it.minutes}))}}}}
   item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("دیروز",hours(yesterday.sumOf{it.minutes}),Modifier.weight(1f),Color(0xFF5595E8));Metric("این هفته",hours(week.sumOf{it.minutes}),Modifier.weight(1f),mint)}}
   item{Card(shape=RoundedCornerShape(22.dp)){Column(Modifier.padding(18.dp)){Text("مقایسه با هفته قبل",fontWeight=FontWeight.Bold);val a=week.sumOf{it.minutes};val b=prev.sumOf{it.minutes};Text(if(b==0)"هفته جاری: "+(a/60)+" ساعت • داده هفته قبل کافی نیست" else "تغییر: "+((a-b)*100/b)+"٪",color=violet,fontSize=20.sp,fontWeight=FontWeight.Bold);Compare(a,b)}}}
   item{Card(shape=RoundedCornerShape(22.dp)){Column(Modifier.padding(18.dp)){Text("روند ۷ روز اخیر",fontWeight=FontWeight.Bold);WeeklyChart(records)}}}
   item{Card(shape=RoundedCornerShape(22.dp)){Column(Modifier.padding(18.dp)){Text("زمان مطالعه به تفکیک درس",fontWeight=FontWeight.Bold);SubjectsChart(records)}}}
   item{Text("آخرین فعالیت‌ها",fontSize=18.sp,fontWeight=FontWeight.Bold)}
   items(records.takeLast(4).reversed()){r->RecordCard(r)}
  }
  1->Column(Modifier.fillMaxSize().padding(p).padding(20.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){Header("ثبت اطلاعات روزانه","یک جلسه جدید");Card(shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){SubjectPicker(subject){subject=it};OutlinedTextField(mins,{mins=it},Modifier.fillMaxWidth(),label={Text("مدت مطالعه (دقیقه)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true);OutlinedTextField(tests,{tests=it},Modifier.fillMaxWidth(),label={Text("تعداد تست")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true);Text("تاریخ ثبت: امروز",color=muted);Button(onClick={val m=mins.toIntOrNull()?:0;val t=tests.toIntOrNull()?:-1;if(m>0&&t>=0){records.add(StudyRecord(System.currentTimeMillis(),subject,m,t,todayKey));save();mins="70";tests="0";tab=0}},Modifier.fillMaxWidth().height(52.dp),shape=RoundedCornerShape(15.dp)){Icon(Icons.Rounded.Add,null);Text("  ذخیره جلسه")}}}}
  2->LazyColumn(Modifier.fillMaxSize().padding(p).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){item{Header("تحلیل و گزارش","عملکرد تحصیلی")};item{Metric("کل زمان مطالعه",hours(records.sumOf{it.minutes}),Modifier.fillMaxWidth(),violet)};item{Metric("مجموع تست‌ها",records.sumOf{it.tests}.toString(),Modifier.fillMaxWidth(),mint)};item{Card{Column(Modifier.padding(18.dp)){Text("مقایسه هفتگی",fontWeight=FontWeight.Bold);Compare(week.sumOf{it.minutes},prev.sumOf{it.minutes})}}};item{Card{Column(Modifier.padding(18.dp)){Text("روند هفت روز",fontWeight=FontWeight.Bold);WeeklyChart(records)}}};item{Card{Column(Modifier.padding(18.dp)){Text("تفکیک درس‌ها",fontWeight=FontWeight.Bold);SubjectsChart(records)}}}}
  else->LazyColumn(Modifier.fillMaxSize().padding(p).padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Header("مدیریت داده‌ها","سوابق مطالعه")};if(records.isEmpty())item{Text("هنوز جلسه‌ای ثبت نشده است.",color=muted)};itemsIndexed(records.toList().reversed()){ri,r->val i=records.lastIndex-ri;Card(shape=RoundedCornerShape(18.dp)){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(r.subject,fontWeight=FontWeight.Bold);Text(r.date+" • "+r.minutes+" دقیقه • "+r.tests+" تست",color=muted,fontSize=11.sp)};IconButton(onClick={edit=i;es=r.subject;em=r.minutes.toString();et=r.tests.toString()}){Icon(Icons.Rounded.Edit,null,tint=violet)};IconButton(onClick={records.removeAt(i);save()}){Icon(Icons.Rounded.DeleteOutline,null,tint=Color.Red)}}}}}
 }
 }
 }
 if(edit>=0&&edit<records.size)AlertDialog(onDismissRequest={edit=-1},title={Text("ویرایش فعالیت")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){SubjectPicker(es){es=it};OutlinedTextField(em,{em=it},label={Text("دقیقه")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number));OutlinedTextField(et,{et=it},label={Text("تعداد تست")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))}},confirmButton={TextButton(onClick={val m=em.toIntOrNull();val t=et.toIntOrNull();if(m!=null&&m>0&&t!=null&&t>=0){records[edit]=records[edit].copy(subject=es,minutes=m,tests=t);save();edit=-1}}){Text("ذخیره")}},dismissButton={TextButton(onClick={edit=-1}){Text("انصراف")}})
 }
}
@Composable private fun Header(k:String,t:String){Column(Modifier.padding(top=20.dp,bottom=6.dp)){Text(k,color=violet,fontSize=12.sp,fontWeight=FontWeight.Bold);Text(t,fontSize=27.sp,fontWeight=FontWeight.Bold,color=ink)}}
@Composable private fun DarkStat(a:String,b:String){Column{Text(a,color=Color.LightGray,fontSize=11.sp);Text(b,color=Color.White,fontWeight=FontWeight.Bold)}}
@Composable private fun Metric(t:String,v:String,m:Modifier,c:Color){Card(m,shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(15.dp)){Box(Modifier.size(8.dp).clip(CircleShape).background(c));Spacer(Modifier.height(8.dp));Text(v,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(t,color=muted,fontSize=12.sp)}}}
@Composable private fun Compare(a:Int,b:Int){val mx=maxOf(a,b,1).toFloat();Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("این هفته • "+(a/60)+" ساعت",fontSize=12.sp);Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(paper)){Box(Modifier.fillMaxWidth(a/mx).fillMaxHeight().background(violet,CircleShape))};Text("هفته قبل • "+(b/60)+" ساعت",fontSize=12.sp);Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(paper)){Box(Modifier.fillMaxWidth(b/mx).fillMaxHeight().background(Color(0xFF5595E8),CircleShape))}}}
@Composable private fun WeeklyChart(records:List<StudyRecord>){val ds=(6 downTo 0).map{LocalDate.now().minusDays(it.toLong())};val vs=ds.map{d->records.filter{it.date==d.format(fmt)}.sumOf{it.minutes}};val mx=(vs.maxOrNull()?:0).coerceAtLeast(60).toFloat();Row(Modifier.fillMaxWidth().height(150.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.Bottom){ds.forEachIndexed{i,d->Column(Modifier.weight(1f).fillMaxHeight(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Bottom){Text(if(vs[i]==0)"—" else vs[i].toString(),fontSize=9.sp,color=muted);Spacer(Modifier.height(5.dp));Box(Modifier.width(20.dp).weight(1f).clip(RoundedCornerShape(7.dp)).background(paper),contentAlignment=Alignment.BottomCenter){Box(Modifier.fillMaxWidth().fillMaxHeight((vs[i]/mx).coerceIn(0.03f,1f)).background(if(i==6)violet else Color(0xFFBDB7F1),RoundedCornerShape(7.dp)))};Spacer(Modifier.height(6.dp));Text(listOf("د","س","چ","پ","ج","ش","ی")[i],fontSize=10.sp,color=muted)}}}}
@Composable private fun SubjectsChart(records:List<StudyRecord>){val data=records.groupBy{it.subject}.mapValues{e->e.value.sumOf{it.minutes}}.filterValues{it>0};val mx=(data.values.maxOrNull()?:1).toFloat();if(data.isEmpty())Text("با ثبت مطالعه، نمودار درس‌ها نمایش داده می‌شود.",color=muted);data.entries.sortedByDescending{it.value}.forEach{(s,v)->Column(Modifier.padding(top=10.dp)){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(s,fontSize=13.sp);Text(hours(v),fontSize=12.sp,color=muted)};Spacer(Modifier.height(5.dp));Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(paper)){Box(Modifier.fillMaxWidth(v/mx).fillMaxHeight().background(violet,CircleShape))}}}}
@OptIn(ExperimentalMaterial3Api::class) @Composable private fun SubjectPicker(s:String,on:(String)->Unit){var open by remember{mutableStateOf(false)};ExposedDropdownMenuBox(open,{open=it}){OutlinedTextField(s,{},Modifier.fillMaxWidth().menuAnchor(),readOnly=true,label={Text("درس")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(open)});ExposedDropdownMenu(open,{open=false}){subjects.forEach{DropdownMenuItem(text={Text(it)},onClick={on(it);open=false})}}}}
@Composable private fun RecordCard(r:StudyRecord){Card(shape=RoundedCornerShape(16.dp)){Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Rounded.MenuBook,null,tint=violet);Spacer(Modifier.width(10.dp));Column{Text(r.subject,fontWeight=FontWeight.SemiBold);Text(r.minutes.toString()+" دقیقه • "+r.tests+" تست",color=muted,fontSize=11.sp)}}}}
private fun hours(m:Int)=if(m<60)m.toString()+" دقیقه" else (m/60).toString()+" ساعت و "+(m%60)+" دقیقه"
