# IOD-L11-Delta

## Scenario Quality Checker (SQC)

Aplikacja do analizy i weryfikacji jakości scenariuszy wymagań.

## Przykładowy scenariusz

```text
Tytuł: Dodanie książki
Aktorzy: Bibliotekarz
Aktor systemowy: System

1. Bibliotekarz wybiera opcje dodania nowej pozycji książkowej
2. Wyświetla się formularz.
3. Bibliotekarz podaje dane książki.
4. IF: Bibliotekarz pragnie dodać egzemplarze książki
   4.1. Bibliotekarz wybiera opcję definiowania egzemplarzy
   4.2. System prezentuje zdefiniowane egzemplarze
   4.3. FOR EACH egzemplarz:
        4.3.1. Bibliotekarz wybiera opcję dodania egzemplarza
        4.3.2. System prosi o podanie danych egzemplarza
        4.3.3. Bibliotekarz podaje dane egzemplarza i zatwierdza.
        4.3.4. System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy.
5. Bibliotekarz zatwierdza dodanie książki.
6. System informuje o poprawnym dodaniu książki.
```

## Format JSON scenariusza

Scenariusz przesyłany do aplikacji (parsowany za pomocą Spring Boot / Jackson do modelu `Scenario`) ma następującą strukturę:

| Pole | Typ | Opis |
| --- | --- | --- |
| `title` | `string` | Tytuł scenariusza |
| `actors` | `string[]` | Lista nazw aktorów zewnętrznych (mapowana na `List<Actor>`) |
| `systemActor` | `string` | Nazwa aktora systemowego (mapowana na `Actor`) |
| `steps` | `Step[]` | Lista kroków najwyższego poziomu |
| `steps[].text` | `string` | Treść kroku |
| `steps[].substeps` | `Step[]` *(opcjonalne)* | Rekurencyjna lista podkroków (dowolny poziom zagnieżdżenia) |

### Przykładowy JSON

```json
{
  "title": "Dodanie książki",
  "actors": [
    "Bibliotekarz"
  ],
  "systemActor": "System",
  "steps": [
    {
      "text": "Bibliotekarz wybiera opcje dodania nowej pozycji książkowej"
    },
    {
      "text": "Wyświetla się formularz."
    },
    {
      "text": "Bibliotekarz podaje dane książki."
    },
    {
      "text": "IF: Bibliotekarz pragnie dodać egzemplarze książki",
      "substeps": [
        {
          "text": "Bibliotekarz wybiera opcję definiowania egzemplarzy"
        },
        {
          "text": "System prezentuje zdefiniowane egzemplarze"
        },
        {
          "text": "FOR EACH egzemplarz:",
          "substeps": [
            {
              "text": "Bibliotekarz wybiera opcję dodania egzemplarza"
            },
            {
              "text": "System prosi o podanie danych egzemplarza"
            },
            {
              "text": "Bibliotekarz podaje dane egzemplarza i zatwierdza."
            },
            {
              "text": "System informuje o poprawnym dodaniu egzemplarza i prezentuje zaktualizowaną listę egzemplarzy."
            }
          ]
        }
      ]
    },
    {
      "text": "Bibliotekarz zatwierdza dodanie książki."
    },
    {
      "text": "System informuje o poprawnym dodaniu książki."
    }
  ]
}
```

## Dokumentacja

- Diagram klas UML
- Diagram sekwencji UML – POST /api/scenarios/step-count

![Diagram klas](docs/uml/class-diagram.png)

![Diagram sekwencji](docs/uml/sequence-diagram.png)
