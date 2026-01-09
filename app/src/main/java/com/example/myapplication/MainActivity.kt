package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Seed the database on first launch if it's empty
        lifecycleScope.launch(Dispatchers.IO) {
            if (db.employeeDao().count() == 0) {
                 val initialEmployees = listOf(
                    EmployeeEntity(name = "Alice Reynolds", department = "Engineering", role = "Senior Developer", rating = 4.8f),
                    EmployeeEntity(name = "Bob Chen", department = "Engineering", role = "Junior Developer", rating = 4.2f),
                    EmployeeEntity(name = "Charlie Davis", department = "Marketing", role = "Marketing Head", rating = 4.9f),
                    EmployeeEntity(name = "Diana Prince", department = "Sales", role = "Sales Executive", rating = 4.7f),
                    EmployeeEntity(name = "Ethan Hunt", department = "Support", role = "Support Specialist", rating = 4.5f),
                    EmployeeEntity(name = "Fiona Glenanne", department = "Engineering", role = "QA Engineer", rating = 4.6f),
                    EmployeeEntity(name = "George Costanza", department = "Sales", role = "Sales Manager", rating = 4.4f),
                    EmployeeEntity(name = "Hannah Montana", department = "Marketing", role = "Social Media Manager", rating = 4.9f),
                    EmployeeEntity(name = "Indiana Jones", department = "HR", role = "Recruiter", rating = 4.3f),
                    EmployeeEntity(name = "Jack Sparrow", department = "Support", role = "Support Lead", rating = 4.1f),
                    EmployeeEntity(name = "Kramer", department = "Operations", role = "Consultant", rating = 3.8f),
                    EmployeeEntity(name = "Elaine Benes", department = "Marketing", role = "Content Writer", rating = 4.5f),
                    EmployeeEntity(name = "Jerry Seinfeld", department = "Creative", role = "Lead Comedian", rating = 4.9f),
                    EmployeeEntity(name = "Michael Scott", department = "Sales", role = "Regional Manager", rating = 4.0f),
                    EmployeeEntity(name = "Dwight Schrute", department = "Sales", role = "Assistant to the RM", rating = 4.8f),
                    EmployeeEntity(name = "Jim Halpert", department = "Sales", role = "Sales Representative", rating = 4.6f),
                    EmployeeEntity(name = "Pam Beesly", department = "Office", role = "Office Administrator", rating = 4.7f),
                    EmployeeEntity(name = "Leslie Knope", department = "Government", role = "Deputy Director", rating = 5.0f),
                    EmployeeEntity(name = "Ron Swanson", department = "Government", role = "Director", rating = 4.9f),
                    EmployeeEntity(name = "April Ludgate", department = "Government", role = "Assistant", rating = 4.2f),
                    EmployeeEntity(name = "Andy Dwyer", department = "Entertainment", role = "Musician", rating = 3.5f),
                    EmployeeEntity(name = "Tom Haverford", department = "Government", role = "Administrator", rating = 4.1f),
                    EmployeeEntity(name = "Ann Perkins", department = "Health", role = "Nurse", rating = 4.8f),
                    EmployeeEntity(name = "Chris Traeger", department = "Government", role = "City Manager", rating = 4.9f),
                    EmployeeEntity(name = "Ben Wyatt", department = "Finance", role = "Accountant", rating = 4.7f)
                )
                db.employeeDao().insertAll(initialEmployees)
            }
        }

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(color = Slate, modifier = Modifier.fillMaxSize()) {
                    AppNavigation(db)
                }
            }
        }
    }
}