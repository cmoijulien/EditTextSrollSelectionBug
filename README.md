Selection in compose TextField not scroll automatically

https://youtube.com/shorts/oxmj-x8tGHc

## Le bug

Plusieurs `OutlinedTextField` contenant un long texte sont placés dans une `Column` avec `verticalScroll`. Quand on sélectionne du texte et qu'on glisse une poignée de sélection vers le bas de l'écran, la colonne ne défile pas : la poignée passe sous le clavier et la sélection reste limitée au texte visible.

Le bug est toujours présent avec Compose BOM 2026.11.01 (foundation 1.13.0) et foundation 1.14.0-alpha01, aussi bien avec l'API `value` / `onValueChange` qu'avec `TextFieldState`.

## Cause

D'après le code source de Compose foundation :

- Le défilement automatique pendant une sélection existe, mais uniquement pour `SelectionContainer` (flag `ComposeFoundationFlags.isSelectionAutoScrollEnabled`). Les TextField n'en bénéficient pas.
- Pendant le glissement d'une poignée, la position est calculée comme « position de départ + distance parcourue par le doigt », dans les coordonnées du champ (`TextFieldSelectionState.detectSelectionHandleDragGestures`). Si le parent défile, ce calcul n'en tient pas compte : la poignée se décale par rapport au doigt et la sélection ne s'étend pas toute seule.

Une vraie correction doit donc venir de Compose.

## Contournement

1. **`imePadding()` appliqué avant `verticalScroll`** (`MainActivity.kt`). Placé après, il ajoute du padding au contenu : la zone sous le clavier est alors considérée comme visible et rien n'est remonté au-dessus.

2. **`rememberSelectionAutoScroll(state)`** (`SelectionAutoScroll.kt`). À chaque changement de sélection non vide, on repère l'extrémité qui a bougé (celle qu'on glisse) et on demande aux parents, via `BringIntoViewRequester`, de la garder visible avec une marge.

```kotlin
val selectionAutoScroll = rememberSelectionAutoScroll(state)
OutlinedTextField(
    state = state,
    onTextLayout = selectionAutoScroll.onTextLayout,
    modifier = Modifier.then(selectionAutoScroll.modifier),
)
```

### Limites

- Ce n'est pas un vrai défilement automatique : si le doigt reste immobile au bord, la page ne continue pas à défiler. Chaque geste prolonge la sélection de la distance parcourue par le doigt ; il faut reprendre la poignée pour continuer.
- Après un défilement, la poignée se retrouve un peu au-dessus du doigt.
- La position du texte dans le champ (16dp) est une estimation adaptée à `OutlinedTextField`.

Le gain principal : la poignée reste visible au lieu de passer sous le clavier, et on n'a plus besoin de défiler à la main entre deux gestes.
