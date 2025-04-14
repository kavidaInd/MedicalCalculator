package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import org.mariuszgromada.math.mxparser.Expression
import timber.log.Timber

class CustomPathParser {

    fun parseAndEvaluate(formula: String, variables: Map<String, Any>): Double {
        Timber.d("Original Formula: $formula")
        Timber.d("Variables: $variables")

        val regex = Regex("""if\s*\(([^)]+)\)\s*then\s*\(([^)]+)\)\s*else\s*\(([^)]+)\)""")
        val match = regex.find(formula)

        val selectedExpression = if (match != null) {
            val condition = match.groupValues[1].trim()
            val trueExpression = match.groupValues[2].trim()
            val falseExpression = match.groupValues[3].trim()

            val conditionResult = evaluateCondition(condition, variables)
            Timber.d("Condition Result: $conditionResult -> Selected Formula: ${if (conditionResult) trueExpression else falseExpression}")

            if (conditionResult) trueExpression else falseExpression
        } else {
            formula
        }

        val substitutedExpression = substituteVariables(selectedExpression, variables)
        Timber.d("Substituted Expression: $substitutedExpression")

        return evaluateMath(substitutedExpression)
    }

    private fun substituteVariables(expression: String, variables: Map<String, Any>): String {
        var substituted = expression
        variables.forEach { (key, value) ->
            val sanitizedKey = sanitizeVariableName(key)
            val formattedValue = formatValueForSubstitution(value)

            Timber.d("Substituting $sanitizedKey with $formattedValue")
            substituted = substituted.replace("\\b$sanitizedKey\\b".toRegex(), formattedValue)
        }
        return substituted
    }

    private fun evaluateCondition(condition: String, variables: Map<String, Any>): Boolean {
        var evaluatedCondition = condition

        // Handle custom "value in variable" condition logic
        val inRegex = Regex("""["']?(\w+)["']?\s+in\s+(\w+)""")
        val inMatch = inRegex.find(condition)
        if (inMatch != null) {
            val valueToCheck = inMatch.groupValues[1]
            val variableName = inMatch.groupValues[2]
            val listValue = variables[variableName]
            if (listValue is List<*>) {
                val result = listValue.map { it.toString() }.contains(valueToCheck)
                Timber.d("\"$valueToCheck\" in $variableName: $result")
                return result
            } else {
                Timber.w("Variable $variableName is not a list or is missing in variables.")
            }
        }

        // Replace variables in the condition
        variables.forEach { (key, value) ->
            val sanitizedKey = sanitizeVariableName(key)
            val formattedValue = formatValueForSubstitution(value)
            evaluatedCondition = evaluatedCondition.replace("\\b$sanitizedKey\\b".toRegex(), formattedValue)
        }

        Timber.d("Evaluated Condition String: $evaluatedCondition")

        // Handle string comparisons
        val stringCompareRegex = Regex("""(["']?)(\w+)\1\s*(==|!=)\s*(["']?)(\w+)\4""")
        val match = stringCompareRegex.find(evaluatedCondition)
        if (match != null) {
            val leftOperand = match.groupValues[2]
            val operator = match.groupValues[3]
            val rightOperand = match.groupValues[5]
            return if (operator == "==") leftOperand == rightOperand else leftOperand != rightOperand
        }

        // Handle logical conditions (&&, ||)
        if (evaluatedCondition.contains("&&") || evaluatedCondition.contains("||")) {
            evaluatedCondition = evaluatedCondition.replace("&&", " and ").replace("||", " or ")
        }

        // Handle boolean values
        evaluatedCondition = evaluatedCondition.replace("true", "1").replace("false", "0")

        // Evaluate numeric expression with mXparser
        val conditionExpression = Expression(evaluatedCondition)
        val result = conditionExpression.calculate()

        Timber.d("Condition Evaluation Result: $result")
        return result == 1.0
    }

    private fun sanitizeVariableName(name: String): String {
        return name.trim().replace(Regex("[^A-Za-z0-9_]"), "_").lowercase()
    }

    private fun formatValueForSubstitution(value: Any): String {
        return when (value) {
            is String -> "\"$value\""
            is Boolean -> if (value) "1" else "0"
            is List<*> -> value.joinToString(prefix = "{", postfix = "}") {
                when (it) {
                    is String -> "\"$it\""
                    is Number -> it.toString()
                    else -> "\"$it\""
                }
            }
            else -> value.toString()
        }
    }

    private fun evaluateMath(expression: String): Double {
        Timber.d("Evaluating Math Expression: $expression")

        val exp = Expression(expression)
        val result = exp.calculate()

        if (!result.isFinite()) {
            throw CustomPathParserException("Invalid mathematical operation in expression: $expression")
        }

        Timber.d("Result: $result")
        return result
    }

    class CustomPathParserException(message: String) : Exception(message)
}