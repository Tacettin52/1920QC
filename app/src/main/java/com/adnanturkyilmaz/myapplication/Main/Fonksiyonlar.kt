package com.adnanturkyilmaz.myapplication.Main

import android.content.Context
import android.os.Environment
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AlertDialog
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.*

fun yemekAlertMessage(context: Context,baslik:String?,mesaj:String?) {

    val ad = AlertDialog.Builder(context)

    ad.setTitle(baslik)
    ad.setMessage(mesaj)

    ad.create().show()
}

fun now():String{

    val instant =Instant.now()
    val ldt = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())

    val gun =ldt.dayOfMonth
    val ay =ldt.monthValue
    val yil =ldt.year
    val tarih = "$gun.$ay.$yil"
    return tarih
}



