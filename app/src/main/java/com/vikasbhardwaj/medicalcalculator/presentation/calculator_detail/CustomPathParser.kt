package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import org.mariuszgromada.math.mxparser.Expression
import timber.log.Timber

class CustomPathParser {

    fun parseAndEvaluate(formula: String, variables: Map<String, Any>): Double {
        Timber.d("Original Formula: $formula")
        Timber.d("Variables: $variables")

        // Check for if-else expression using regex
        val regex = Regex("""if\s*\(([^)]+)\)\s*then\s*\(([^)]+)\)\s*else\s*\(([^)]+)\)""")
        val match = regex.find(formula)

        val selectedExpression = if (match != null) {
            // Handle if-else logic
            val condition = match.groupValues[1].trim()
            val trueExpression = match.groupValues[2].trim()
            val falseExpression = match.groupValues[3].trim()

            val conditionResult = evaluateCondition(condition, variables)
            Timber.d("Condition Result: $conditionResult -> Selected Formula: ${if (conditionResult) trueExpression else falseExpression}")
            if (conditionResult) trueExpression else falseExpression
        } else {
            // No if-else, evaluate directly
            formula
        }

        // Perform variable substitution
        val substitutedExpression = substituteVariables(selectedExpression, variables)
        Timber.d("Substituted Expression: $substitutedExpression")

        return evaluateMath(substitutedExpression)
    }

    private fun substituteVariables(expression: String, variables: Map<String, Any>): String {
        var substituted = expression
        variables.forEach { (key, value) ->
            val sanitizedKey = sanitizeVariableName(key)
            val variableValue = if (value is String) "\"$value\"" else value.toString()
            Timber.d("Substituting $sanitizedKey with $variableValue")
            substituted = substituted.replace("\\b$sanitizedKey\\b".toRegex(), variableValue)
        }
        return substituted
    }

    private fun evaluateCondition(condition: String, variables: Map<String, Any>): Boolean {
        var evaluatedCondition = condition

        // Perform variable substitution
        variables.forEach { (key, value) ->
            val sanitizedKey = sanitizeVariableName(key)
            val formattedValue = if (value is String) "\"$value\"" else value.toString()
            evaluatedCondition = evaluatedCondition.replace("\\b$sanitizedKey\\b".toRegex(), formattedValue)
        }

        Timber.d("Evaluated Condition: $evaluatedCondition")

        // Handle string comparisons using regex
        val regex = Regex("""(["']?)(\w+)\1\s*(==|!=)\s*(["']?)(\w+)\4""")
        val match = regex.find(evaluatedCondition)

        if (match != null) {
            val leftOperand = match.groupValues[2]
            val operator = match.groupValues[3]
            val rightOperand = match.groupValues[5]
            return if (operator == "==") leftOperand == rightOperand else leftOperand != rightOperand
        }

        // Evaluate numeric conditions using mXparser
        val conditionExpression = Expression(evaluatedCondition)
        return conditionExpression.calculate() == 1.0
    }

    private fun sanitizeVariableName(name: String): String {
        return name.trim().replace(" ", "_").lowercase()
    }

    private fun evaluateMath(expression: String): Double {
        Timber.d("Evaluating Math Expression: $expression")
        val exp = Expression(expression)
        val result = exp.calculate()

        if (!result.isFinite()) {
            throw IllegalArgumentException("Invalid mathematical operation in expression: $expression")
        }
        Timber.d("Result: $result")
        return result
    }
}
