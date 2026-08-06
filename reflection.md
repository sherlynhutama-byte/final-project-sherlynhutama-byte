Reflection

# Personal Reflection

## 1. Object-Oriented Programming (OOP) Applied

Throughout this project, I applied several Object-Oriented Programming (OOP) concepts to design and develop the Food Pantry Management application. One of the main OOP concepts used was inheritance. I created an abstract `User` class that acts as a parent class for different user roles, such as `PantryCoordinator` and `Requester`. This allowed common attributes such as ID, name, and password to be reused while allowing each subclass to have its own specific behaviours. For example, a Pantry Coordinator can manage donations and distribution plans, while a Requester can submit food requests.

Polymorphism was also applied through the use of the `User` parent type. The application can store different user types together while still allowing each object to behave differently depending on its actual subclass. This made the login system easier to manage because the program can identify whether the logged-in user is a coordinator or requester and display the appropriate dashboard.

I also implemented abstraction by using abstract classes and separating responsibilities into different components. For example, repository classes such as `UserRepo` and `FoodRepo` handle data loading and saving, while service classes such as `InventoryService` and `DistributionService` handle business logic. This separation made the code easier to maintain and reduced the amount of duplicated code.

Generic programming was applied through the use of reusable structures such as repositories and collections. `ListBuffer` was used to manage dynamic data such as users, food items, and distribution plans. This helped the application handle changes in data during runtime.

## 2. Problems Faced During Development

One of the main challenges I faced was understanding how different parts of the application should communicate with each other. Initially, my inventory data only existed while the program was running, meaning all changes were lost after closing the application. I solved this by implementing CSV saving and loading through repository classes, allowing changes such as updated quantities and new food items to persist.

Another problem was integrating ScalaFX with the backend logic. Connecting buttons, text fields, and list views to the existing classes required careful handling because UI code and application logic could easily become mixed together. I had to restructure parts of my code so that actions performed in the interface correctly updated repositories and services.

I also encountered difficulties with file loading, especially when moving CSV files into the resources folder. The program initially could not locate the files because the resources folder was not configured correctly. After investigating the issue, I learned how `Source.fromResource()` works and how project structure affects file access.

## 3. Strengths and Weaknesses

One of my strengths during this project was my ability to adapt and improve the system when problems occurred. Instead of only relying on generated code, I reviewed the suggestions, tested them, and modified them according to my requirements. I also improved the structure of the application by separating models, repositories, services, and UI components.

Another strength was my understanding of OOP principles. I was able to apply inheritance, abstraction, and polymorphism in a practical application rather than only using them in small examples.

However, one weakness was that I initially depended too much on AI-generated solutions when creating some parts of the application. Although AI helped speed up development, some generated code contained errors or did not completely match my requirements. This taught me that AI should be treated as a supporting tool rather than a replacement for understanding the code.

Another weakness was that my initial planning of the system architecture was not detailed enough. Some features, such as saving data and connecting inventory updates with repositories, had to be redesigned later. In the future, I would spend more time planning the class relationships and data flow before starting implementation.

Overall, this project improved my understanding of OOP, software design, and debugging. I learned that creating a functional application requires not only writing code but also designing a maintainable structure and continuously improving the system based on testing.