package com.maheswara660.numerix

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalculatorViewModelTest {

    private lateinit var viewModel: CalculatorViewModel

    @Before
    fun setUp() {
        viewModel = CalculatorViewModel()
    }

    @Test
    fun testBasicAddition() {
        viewModel.onNumberClick("5")
        viewModel.onOperatorClick("+")
        viewModel.onNumberClick("3")
        viewModel.onCalculateClick()

        val state = viewModel.uiState.value
        assertEquals("8", state.displayResult)
        assertNull(state.errorMessage)
        assertTrue(state.isCalculated)
        assertEquals(1, state.history.size)
        assertEquals("5 + 3", state.history[0].expression)
        assertEquals("8", state.history[0].result)
    }

    @Test
    fun testBasicSubtraction() {
        viewModel.onNumberClick("1")
        viewModel.onNumberClick("5")
        viewModel.onOperatorClick("-")
        viewModel.onNumberClick("9")
        viewModel.onCalculateClick()

        val state = viewModel.uiState.value
        assertEquals("6", state.displayResult)
    }

    @Test
    fun testBasicMultiplication() {
        viewModel.onNumberClick("4")
        viewModel.onOperatorClick("×")
        viewModel.onNumberClick("7")
        viewModel.onCalculateClick()

        val state = viewModel.uiState.value
        assertEquals("28", state.displayResult)
    }

    @Test
    fun testBasicDivision() {
        viewModel.onNumberClick("2")
        viewModel.onNumberClick("0")
        viewModel.onOperatorClick("÷")
        viewModel.onNumberClick("4")
        viewModel.onCalculateClick()

        val state = viewModel.uiState.value
        assertEquals("5", state.displayResult)
    }

    @Test
    fun testDivisionByZeroErrorHandling() {
        viewModel.onNumberClick("9")
        viewModel.onOperatorClick("÷")
        viewModel.onNumberClick("0")
        viewModel.onCalculateClick()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertEquals("Cannot divide by zero", state.errorMessage)
    }

    @Test
    fun testContinuousCalculationChaining() {
        // Step 1: 5 + 3 = 8
        viewModel.onNumberClick("5")
        viewModel.onOperatorClick("+")
        viewModel.onNumberClick("3")
        viewModel.onCalculateClick()
        assertEquals("8", viewModel.uiState.value.displayResult)

        // Step 2: Hit operator '+' -> starts next calculation with '8'
        viewModel.onOperatorClick("×")
        viewModel.onNumberClick("2")
        viewModel.onCalculateClick()
        assertEquals("16", viewModel.uiState.value.displayResult)
        assertEquals(2, viewModel.uiState.value.history.size)
    }

    @Test
    fun testClearResetsState() {
        viewModel.onNumberClick("7")
        viewModel.onOperatorClick("+")
        viewModel.onNumberClick("8")
        viewModel.onClearClick()

        val state = viewModel.uiState.value
        assertEquals("", state.expression)
        assertEquals("0", state.displayResult)
        assertNull(state.errorMessage)
    }

    @Test
    fun testBackspace() {
        viewModel.onNumberClick("1")
        viewModel.onNumberClick("2")
        viewModel.onNumberClick("3")
        viewModel.onBackspaceClick()

        assertEquals("12", viewModel.uiState.value.expression)
    }

    @Test
    fun testToggleSign() {
        viewModel.onNumberClick("1")
        viewModel.onNumberClick("5")
        viewModel.onToggleSignClick()

        assertEquals("-15", viewModel.uiState.value.expression)
    }

    @Test
    fun testPercentage() {
        viewModel.onNumberClick("5")
        viewModel.onNumberClick("0")
        viewModel.onPercentageClick()

        assertEquals("0.5", viewModel.uiState.value.displayResult)
    }

    @Test
    fun testDecimalPointLogic() {
        viewModel.onNumberClick("3")
        viewModel.onDecimalClick()
        viewModel.onNumberClick("1")
        viewModel.onDecimalClick() // Second decimal ignored

        assertEquals("3.1", viewModel.uiState.value.expression)
    }
}
