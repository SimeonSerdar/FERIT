
package hr.ferit.pcbuilder

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hr.ferit.pcbuilder.ui.theme.PCBuilderTheme

@Composable
fun PCBuilderScreen(
    onComponentClick: (PCComponent) -> Unit = {},
    onBuildClick: () -> Unit = {}
) {
    val components = remember {
        listOf(
            PCComponent(1, "Processor", "CPU"),
            PCComponent(2, "Graphics card", "GPU"),
            PCComponent(3, "Motherboard", "MB"),
            PCComponent(4, "Memory", "RAM"),
            PCComponent(5, "Storage", "SSD / HDD"),
            PCComponent(6, "Power supply", "PSU"),
            PCComponent(7, "PC Case", "CASE")
        )
    }

    var query by remember { mutableStateOf("") }

    val visibleComponents = components.filter {
        it.name.contains(query.trim(), ignoreCase = true) ||
                it.category.contains(query.trim(), ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "PC Builder",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            BuildSummaryHeader(
                components = components,
                onBuildClick = onBuildClick
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search components") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Components",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(visibleComponents, key = { it.id }) { component ->
            ComponentItem(
                component = component,
                onClick = { onComponentClick(component) },
                modifier = Modifier.animateItem()
            )
        }

        item {
            AnimatedVisibility(
                visible = visibleComponents.isEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text("No components found")
            }
        }
    }
}

@Composable
fun BuildSummaryHeader(
    components: List<PCComponent>,
    onBuildClick: () -> Unit
) {
    val selected = components.count {
        it.selectedPart.isNotEmpty()
    }

    val totalPrice = components.sumOf { it.price }

    val progress by animateFloatAsState(
        targetValue = selected.toFloat() / components.size,
        label = "buildProgress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "My PC Build",
                style = MaterialTheme.typography.titleLarge
            )

            AnimatedContent(
                targetState = selected,
                label = "selectedComponents"
            ) { number ->
                Text("$number / ${components.size} components selected")
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total price")

                Text(
                    text = "$totalPrice €",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Button(
                onClick = onBuildClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View build")
            }
        }
    }
}

@Composable
fun ComponentItem(
    component: PCComponent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = component.category,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = component.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = if (component.selectedPart.isEmpty())
                        "Not selected"
                    else
                        component.selectedPart,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(onClick = onClick) {
                Text("+")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PCBuilderPreview() {
    PCBuilderTheme(darkTheme = true) {
        Surface {
            PCBuilderScreen()
        }
    }
}
