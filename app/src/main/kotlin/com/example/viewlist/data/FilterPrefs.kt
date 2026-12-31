package com.example.viewlist.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.filterDataStore: DataStore<Preferences> by preferencesDataStore(name = "filters")

val KEY_VIEWED_CAT  = stringPreferencesKey("viewed_cat")
val KEY_PLANNED_CAT = stringPreferencesKey("planned_cat")

// Sort per tab, stored as "<ORDER>:<asc|desc>", e.g. "TITLE:asc"
val KEY_VIEWED_SORT  = stringPreferencesKey("viewed_sort")
val KEY_PLANNED_SORT = stringPreferencesKey("planned_sort")
