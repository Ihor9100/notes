package com.example.notes.features.listNotes

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.domainn.entity.NoteEntity
import com.example.domainn.interactor.NotesInteractor
import com.example.notes.features.notes.presentation.NotesViewModel
import com.example.notes.features.notes.presentation.State
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.rxjava3.android.plugins.RxAndroidPlugins
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.*

class NotesViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun setUp() {
        RxAndroidPlugins.setInitMainThreadSchedulerHandler { Schedulers.trampoline() }
    }

    @After
    fun tearDown() {
        RxAndroidPlugins.reset()
    }

    @Test
    fun getAllNotes() {

        //Arrange
        val interactor = mockk<NotesInteractor>{
            every { getAllNotes() }.returns(Single.just(listNotes))
        }

        val viewModel = NotesViewModel(interactor, mockk())

        //Act
        viewModel.getAllNotes()

        //Assert
        verify {
            interactor.getAllNotes()
        }
        assertTrue(viewModel.state.value is State.Success)
    }

    companion object{

        val listNotes = List(10) {
            NoteEntity("","",0,0, Date(), Date(), "")
        }
    }
}
