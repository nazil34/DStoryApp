package com.dicoding.storyappdicoding_submission1

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.ui.addStory.AddStoryViewModel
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
class PostStoryViewModelTest{

    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var storyRepository: StoryRepository
    private lateinit var addViewModel: AddStoryViewModel
    private val dummyToken = DummyData.generateDummyToken()
    private val dummyPhoto = DummyData.generateDummyImages()
    private val dummyDesc = DummyData.generateDummyDescription()

    @Before
    fun setUp() {
        addViewModel = AddStoryViewModel(storyRepository)
    }

    @Test
    fun `when addNewStory Should Not Null and Return Success`() {
        val expectedAddStory = MutableLiveData<Result<String>>()
        expectedAddStory.value = Result.Success("Upload Success")
        Mockito.`when`(storyRepository.addNewStory(dummyToken, dummyPhoto, dummyDesc)).thenReturn(expectedAddStory)
        val actualAddStory = addViewModel.addNewStory(dummyToken, dummyPhoto, dummyDesc).getOrAwaitValue()

        Mockito.verify(storyRepository).addNewStory(dummyToken, dummyPhoto, dummyDesc)
        assertNotNull(actualAddStory)
        assertTrue(actualAddStory is Result.Success)
    }

    @Test
    fun `when addNewStory Error and Return Error`() {
        val expectedAddStory = MutableLiveData<Result<String>>()
        expectedAddStory.value = Result.Error("Error")
        Mockito.`when`(storyRepository.addNewStory(dummyToken, dummyPhoto, dummyDesc)).thenReturn(expectedAddStory)
        val actualAddStory = addViewModel.addNewStory(dummyToken, dummyPhoto, dummyDesc).getOrAwaitValue()

        Mockito.verify(storyRepository).addNewStory(dummyToken, dummyPhoto, dummyDesc)
        assertNotNull(actualAddStory)
        assertTrue(actualAddStory is Result.Error)
    }
}