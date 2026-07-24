# VacayApp Class Diagram

```mermaid
classDiagram
    class Vacation {
        +int vacationID
        +String vacationTitle
        +String vacationLodging
        +String startDate
        +String endDate
    }

    class Excursion {
        +int excursionID
        +String excursionTitle
        +int vacationID
        +String excursionDate
    }

    class Repository {
        -ExcursionDAO mExcursionDAO
        -VacationDAO mVacationDAO
        -List~Excursion~ mAllExcursions
        -List~Vacation~ mAllVacations
        +getmAllVacations() List~Vacation~
        +insert(Vacation)
        +update(Vacation)
        +delete(Vacation)
        +getmAllExcursions() List~Excursion~
        +getAssociatedExcursion(int) List~Excursion~
        +insert(Excursion)
        +update(Excursion)
        +delete(Excursion)
    }

    class VacationDAO {
        <<interface>>
        +insert(Vacation) long
        +update(Vacation)
        +delete(Vacation)
        +getAllVacations() List~Vacation~
    }

    class ExcursionDAO {
        <<interface>>
        +insert(Excursion)
        +update(Excursion)
        +delete(Excursion)
        +getAllExcursions() List~Excursion~
        +getAssociatedExcursions(int) List~Excursion~
    }

    class VacationDatabaseBuilder {
        <<abstract>>
        +vacationDAO() VacationDAO
        +excursionDAO() ExcursionDAO
        +getDatabase(Context) VacationDatabaseBuilder
    }

    class MainActivity {
        +static int alertNum
        #onCreate(Bundle)
    }

    class VacationList {
        -Repository repository
        -List~Vacation~ allVacations
        -List~Excursion~ allExcursions
        #onCreate(Bundle)
        #onResume()
        -filter()
    }

    class VacationDetails {
        -Repository repository
        -int vacationID
        #onCreate(Bundle)
        -saveVacation()
        -deleteVacation()
    }

    class ExcursionDetails {
        -Repository repository
        -int excursionID
        #onCreate(Bundle)
        -saveExcursion()
        -deleteExcursion()
    }

    class VacationAdapter {
        -List~Vacation~ mVacations
        +setVacations(List~Vacation~)
    }

    class ExcursionAdapter {
        -List~Excursion~ mExcursions
        +setExcursions(List~Excursion~)
    }

    class SearchUtils {
        <<Utility>>
        +filterVacations(List~Vacation~, List~Excursion~, String, String, String, String) List~Vacation~
    }

    class MyReceiver {
        +onReceive(Context, Intent)
    }

    Repository o-- VacationDAO
    Repository o-- ExcursionDAO
    VacationDatabaseBuilder ..> VacationDAO : creates
    VacationDatabaseBuilder ..> ExcursionDAO : creates
    VacationList --> Repository
    VacationList --> VacationAdapter
    VacationList ..> SearchUtils : uses
    VacationDetails --> Repository
    VacationDetails --> ExcursionAdapter
    ExcursionDetails --> Repository
    VacationDAO ..> Vacation : manages
    ExcursionDAO ..> Excursion : manages
    Vacation "1" -- "*" Excursion : contains
    VacationDetails ..> MyReceiver : schedules
    ExcursionDetails ..> MyReceiver : schedules
```
