package com.dicoding.storyappdicoding_submission1

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.data.remote.response.StoryResponse
import com.dicoding.dstoryapp.ui.maps.MapsViewModel
import com.dicoding.dstoryapp.utils.StoryRepository
import org.junit.Assert.assertEquals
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
class MapsViewModelTest{

    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var storyRepository: StoryRepository
    private lateinit var mapsViewModel: MapsViewModel
    private val dummyToken = DummyData.generateDummyToken()
    private val dummyStory = DummyData.generateDummyStory()

    @Before
    fun setUp() {
        mapsViewModel = MapsViewModel(storyRepository)
    }

    @Test
    fun `when getAllStory with location Should Not Null and Return Success`() {
        val expectedMaps = MutableLiveData<Result<StoryResponse>>()
        expectedMaps.value = Result.Success(dummyStory)
        `when`(storyRepository.getMaps(dummyToken)).thenReturn(expectedMaps)
        val actualMaps = mapsViewModel.getMaps(dummyToken).getOrAwaitValue()

        Mockito.verify(storyRepository).getMaps(dummyToken)
        assertNotNull(actualMaps)
        assertTrue(actualMaps is Result.Success)
        assertEquals(dummyStory, (actualMaps as Result.Success).data)
    }
}