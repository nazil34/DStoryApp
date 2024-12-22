package com.dicoding.storyappdicoding_submission1

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.data.remote.response.LoginResult
import com.dicoding.dstoryapp.ui.auth.login.LoginViewModel
import com.dicoding.dstoryapp.utils.StoryRepository
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class LoginViewModelTest{

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var storyRepository: StoryRepository
    private lateinit var loginViewModel: LoginViewModel
    private val dummyLogin =DummyData.generateDummyLoginResult()
    private val dummyEmail = DummyData.generateDummyEmail()
    private val dummyPassword = DummyData.generateDummyPassword()

    @Before
    fun setUp() {
        loginViewModel = LoginViewModel(storyRepository)
    }

    @Test
    fun `when login Should Not Null and Return Success`() {
        val expectedLogin = MutableLiveData<Result<LoginResult?>>()
        expectedLogin.value = Result.Success(dummyLogin)
        `when`(storyRepository.login(dummyEmail, dummyPassword)).thenReturn(expectedLogin)
        val actualLogin = loginViewModel.login(dummyEmail, dummyPassword).getOrAwaitValue()

        Mockito.verify(storyRepository).login(dummyEmail, dummyPassword)
        assertNotNull(actualLogin)
        assertTrue(actualLogin is Result.Success)
    }

    @Test
    fun `when login Error Should Return Error`() {
        val expectedLogin = MutableLiveData<Result<LoginResult?>>()
        expectedLogin.value = Result.Error("Error")
        `when`(storyRepository.login(dummyEmail, dummyPassword)).thenReturn(expectedLogin)
        val actualLogin = loginViewModel.login(dummyEmail, dummyPassword).getOrAwaitValue()

        Mockito.verify(storyRepository).login(dummyEmail, dummyPassword)
        assertNotNull(actualLogin)
        assertTrue(actualLogin is Result.Error)
    }
}