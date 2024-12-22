package com.dicoding.storyappdicoding_submission1

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.ui.auth.register.RegisterViewModel
import com.dicoding.dstoryapp.utils.StoryRepository
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SignupViewModelTest{

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var storyRepository: StoryRepository
    private lateinit var registerViewModel: RegisterViewModel
    private val dummyName = DummyData.generateDummyName()
    private val dummyEmail = DummyData.generateDummyEmail()
    private val dummyPassword = DummyData.generateDummyPassword()

    @Before
    fun setUp() {
        registerViewModel = RegisterViewModel(storyRepository)
    }

    @Test
    fun `when register Should Not Null and Return Success`() {
        val expectedRegister = MutableLiveData<Result<String>>()
        expectedRegister.value = Result.Success("User Created")
        Mockito.`when`(storyRepository.signup(dummyName, dummyEmail, dummyPassword)).thenReturn(expectedRegister)
        val actualRegister = registerViewModel.register(dummyName, dummyEmail, dummyPassword).getOrAwaitValue()

        Mockito.verify(storyRepository).signup(dummyName, dummyEmail, dummyPassword)
        assertNotNull(actualRegister)
        assertTrue(actualRegister is Result.Success)
    }

    @Test
    fun `when register Error Should Return Error`() {
        val expectedRegister = MutableLiveData<Result<String>>()
        expectedRegister.value = Result.Error("Error")
        Mockito.`when`(storyRepository.signup(dummyName, dummyEmail, dummyPassword)).thenReturn(expectedRegister)
        val actualRegister = registerViewModel.register(dummyName, dummyEmail, dummyPassword).getOrAwaitValue()

        Mockito.verify(storyRepository).signup(dummyName, dummyEmail, dummyPassword)
        assertNotNull(actualRegister)
        assertTrue(actualRegister is Result.Error)
    }
}