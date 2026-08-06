import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.layout.*
import scalafx.geometry.Insets
import scalafx.collections.ObservableBuffer
import scalafx.geometry.Pos
import scalafx.geometry.Insets

import Repository.*
import model.*
import service.*
import util.*

object main extends JFXApp3:
  // ai-assisted: #4
  // why: i already made and tested main.scala, but i just used ai to turn it so that its faster
  // ---------------- SHARED APP STATE ----------------
  private val userRepo = UserRepo()
  private val foodRepo = FoodRepo()
  private val donationRepo = DonationRepo()
  private val requestRepo = RequestRepo()
  private val distributionPlanRepo = DistributionPlanRepo()

  private var distributionPlans =
    distributionPlanRepo.getAllPlans
  private val inventory = Inventory(foodRepo)
  private val inventoryService = InventoryService()

  var loggedInUser: Option[User] = None

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage {
      title = "Food Pantry Manager"
      width = 750
      height = 900
      scene = new Scene(buildLoginScreen(), 650, 500)
    }

  // ==================== LOGIN SCREEN ====================
  // ai-assisted: #5
  // why: its faster to have ai create the base screens, and i wasn't sure on how to start, so i had ai start with the screens and then
  // made adjustments where needed according to my vision
  def buildLoginScreen(): StackPane =
    val nameField = new TextField {
      promptText = "Name"
    }
    val passwordField = new PasswordField {
      promptText = "Password"
    }
    val statusLabel = new Label("")

    val loginButton = new Button("Login")
    loginButton.onAction = _ =>
      val name = nameField.text.value
      val password = passwordField.text.value

      userRepo.allUsers.find(u => u.name == name && u.password == password) match
        case Some(user) =>
          loggedInUser = Some(user)
          user match
            case coordinator: PantryCoordinator =>
              stage.scene = new Scene(buildCoordinatorScreen(coordinator), 650, 500)
            case requester: Requester =>
              stage.scene = new Scene(buildRequesterScreen(requester), 650, 500)
            case _ =>
              statusLabel.text = "Logged in, but no dashboard exists for this role."
        case None =>
          statusLabel.text = "Invalid name or password."

    val loginForm = new VBox(10,
      new Label("Login"),
      nameField,
      passwordField,
      loginButton,
      statusLabel
    ) {
      alignment = Pos.Center
      padding = Insets(20)
      maxWidth = 300
    }

    new StackPane {
      children = loginForm
    }
  // ==================== COORDINATOR DASHBOARD ====================

  def buildCoordinatorScreen(coordinator: PantryCoordinator): VBox =

    val welcomeLabel = new Label(s"Welcome, ${coordinator.name} (Coordinator)")

    // --- Log donation ---
    val donorNameField = new TextField { promptText = "Donor name" }
    val foodNameField = new TextField { promptText = "Food name" }
    val quantityField = new TextField { promptText = "Quantity" }
    val donationStatus = new Label("")

    val logDonationButton = new Button("Log Donation")
    logDonationButton.onAction = _ =>
      quantityField.text.value.toIntOption match
        case Some(qty) =>
          coordinator.logDonation(donationRepo, donorNameField.text.value, foodNameField.text.value, qty)
          inventory.applyDonation(
            Donation((math.random() * 100000).toLong,
              donorNameField.text.value,
              foodNameField.text.value,
              qty)
          )
          val donor = StringHelper.normalize(donorNameField.text.value)
          val food = StringHelper.normalize(foodNameField.text.value)
          inventoryService.log(s"Donation logged: $donor donated $qty of $food")
          inventoryService.checkLowStock(inventory.getAllItems)
          donationStatus.text = "Donation logged."
          donorNameField.clear(); foodNameField.clear(); quantityField.clear()
        case None =>
          donationStatus.text = "Quantity must be a number."

    val donationSection = new VBox(5,
      new Label("Log a Donation"),
      donorNameField, foodNameField, quantityField,
      logDonationButton, donationStatus
    )

    // --- Distribution plan ---
    val planFoodNameField = new TextField {
      promptText = "Food name"
    }
    val planQuantityField = new TextField {
      promptText = "Quantity to distribute"
    }
    val planStatus = new Label("")
    val planListView = new ListView[String]()

    def refreshPlanList(): Unit =
      planListView.items = ObservableBuffer.from(
        distributionPlans.map(plan =>
          s"Plan #${plan.planId} | Date: ${plan.date} | " +
            s"${plan.allocItems.map(_.name).mkString(", ")} | " +
            s"Qty: ${plan.quantity} | Status: ${plan.planStatus}"
        )
      )

    refreshPlanList()
    val createPlanButton = new Button("Create Distribution Plan")
    createPlanButton.onAction = _ =>
      val foodName = planFoodNameField.text.value.trim
      val matchingItems =
        inventory.getAllItems.filter(
          _.name.equalsIgnoreCase(foodName)
        )
      if matchingItems.isEmpty then
        planStatus.text =
          s"$foodName does not exist in inventory."

        inventoryService.log(
          s"Distribution plan FAILED — food '$foodName' not found in inventory"
        )
      else
        planQuantityField.text.value.toIntOption match
          case Some(qty) =>
            DistributionService.createPlan(
              (math.random() * 100000).toLong,
              matchingItems,
              qty,
              inventory
            ) match
              case Some(plan) =>
                distributionPlanRepo.addPlan(plan)
                distributionPlans =
                  distributionPlanRepo.getAllPlans
                refreshPlanList()
                val actualFoodName =
                  matchingItems.head.name
                planStatus.text =
                  s"Plan created for $actualFoodName (qty $qty)"
                inventoryService.log(
                  s"Distribution plan created for $actualFoodName (qty $qty)"
                )
                planFoodNameField.clear()
                planQuantityField.clear()
              case None =>
                val actualFoodName =
                  matchingItems.head.name
                planStatus.text =
                  s"Not enough stock to fulfill $actualFoodName."
                inventoryService.log(
                  s"Distribution plan FAILED — insufficient stock for $actualFoodName"
                )
          case None =>
            planStatus.text =
              "Quantity must be a number."

    val completePlanButton =
      new Button("Mark Selected Plan Completed")
    completePlanButton.onAction = _ =>
      val selectedIndex =
        planListView.selectionModel().getSelectedIndex
      if selectedIndex >= 0 then
        val selectedPlan =
          distributionPlans(selectedIndex)
        distributionPlanRepo.removePlan(selectedPlan.planId)
        distributionPlans =
          distributionPlanRepo.getAllPlans
        refreshPlanList()
        inventoryService.log(
          s"Distribution plan #${selectedPlan.planId} marked as completed"
        )
        planStatus.text =
          "Distribution plan completed."
      else
        planStatus.text =
          "Please select a plan first."
    val planSection = new VBox(5,
      new Label("Distribution Plan"),
      planFoodNameField,
      planQuantityField,
      createPlanButton,
      planStatus,
      new Label("Existing Distribution Plans"),
      planListView,
      completePlanButton
    )

    // --- Check low stock ---
    val lowStockStatus = new Label("")
    val checkLowStockButton = new Button("Check Low Stock")

    checkLowStockButton.onAction = _ =>
      inventoryService.checkLowStock(inventory.getAllItems)
      lowStockStatus.text = "Low stock check complete — see logs."

    val lowStockSection = new VBox(5, new Label("Low Stock Check"), checkLowStockButton, lowStockStatus)

    // --- Navigation ---
    val manageInventoryButton = new Button("Inventory")
    manageInventoryButton.onAction = _ =>
      stage.scene = new Scene(buildInventoryScreen(coordinator), 650, 500)

    val viewLogsButton = new Button("Logs")
    viewLogsButton.onAction = _ =>
      stage.scene = new Scene(buildLogsScreen(coordinator), 650, 500)

    val logoutButton = new Button("Logout")
    logoutButton.onAction = _ =>
      loggedInUser = None
      stage.scene = new Scene(buildLoginScreen(), 650, 500)

    val spacer = new Region()

    HBox.setHgrow(spacer, Priority.Always)

    val topBar = new HBox(10,
      manageInventoryButton,
      viewLogsButton,
      spacer,
      logoutButton
    )

    topBar.padding = Insets(10)
    topBar.alignment = Pos.Center

    val root = new VBox(15,
      topBar,
      welcomeLabel,
      donationSection,
      planSection,
      lowStockSection,
    )
    root.padding = Insets(20)
    root

  // ==================== INVENTORY MANAGEMENT PAGE ====================

  def buildInventoryScreen(coordinator: PantryCoordinator): VBox =

    // --- Current inventory list ---
    val inventoryListView = new ListView(
      ObservableBuffer.from(inventory.getAllItems.map(i => s"${i.id} | ${i.name} | qty:${i.quantity}"))
    )

    def refreshInventoryList(): Unit =
      inventoryListView.items = ObservableBuffer.from(
        inventory.getAllItems.map(i => s"${i.id} | ${i.name} | qty:${i.quantity}")
      )

    // --- Add item ---
    val addNameField = new TextField { promptText = "Name" }
    val addQuantityField = new TextField { promptText = "Quantity" }
    val addStatus = new Label("")

    val addItemButton = new Button("Add Item")
    addItemButton.onAction = _ =>
      addQuantityField.text.value.toIntOption match
        case Some(qty) =>
          val newItem = FoodItem(
            (math.random() * 100000).toLong,
            addNameField.text.value,
            qty
          )
          foodRepo.addFood(newItem)
          inventoryService.log(s"Item added: ${newItem.name} (qty $qty)")
          refreshInventoryList()
          inventoryService.checkLowStock(inventory.getAllItems)
          addStatus.text = "Item added."
          addNameField.clear(); addQuantityField.clear()
        case None =>
          addStatus.text = "Quantity must be a number."

    val addSection = new VBox(5, new Label("Add Item"), addNameField, addQuantityField, addItemButton, addStatus)

    // --- Remove item ---
    val removeIdField = new TextField { promptText = "Item ID to remove" }
    val removeStatus = new Label("")

    val removeItemButton = new Button("Remove Item")
    removeItemButton.onAction = _ =>
      removeIdField.text.value.toLongOption match
        case Some(id) =>
          foodRepo.removeFood(id)
          inventoryService.log(s"Item removed: ID $id")
          refreshInventoryList()
          inventoryService.checkLowStock(inventory.getAllItems)
          removeStatus.text = "Item removed."
          removeIdField.clear()
        case None =>
          removeStatus.text = "ID must be a number."

    val removeSection = new VBox(5, new Label("Remove Item"), removeIdField, removeItemButton, removeStatus)

    // --- Update quantity ---
    val updateIdField = new TextField { promptText = "Item ID" }
    val updateQuantityField = new TextField { promptText = "New quantity" }
    val updateStatus = new Label("")

    val updateQuantityButton = new Button("Update Quantity")
    updateQuantityButton.onAction = _ =>
      (updateIdField.text.value.toLongOption, updateQuantityField.text.value.toIntOption) match
        case (Some(id), Some(newQty)) =>
          val success = foodRepo.updateQuantity(id, newQty)
          if success then                                                     // #ai-assisted: #6
            inventoryService.log(s"Quantity updated: ID $id -> $newQty")      //*why: i wasn't sure how to connect update Quantity to Inventory.
            refreshInventoryList()
            inventoryService.checkLowStock(inventory.getAllItems)
            updateStatus.text = "Quantity updated."
          else
            updateStatus.text = "Item ID not found."
          updateIdField.clear(); updateQuantityField.clear()
        case _ =>
          updateStatus.text = "ID and quantity must be numbers."

    val updateSection = new VBox(5,
      new Label("Update Quantity"),
      updateIdField, updateQuantityField, updateQuantityButton, updateStatus
    )

    // --- Requests list with complete button ---
    val requestsListView = new ListView[String]()

    def refreshRequestsList(): Unit =
      requestsListView.items = ObservableBuffer.from(
        requestRepo.getAllRequests.map(r =>
          s"#${r.requestId} | ${r.requesterName} requested ${r.quantity} x ${r.foodName} | ${r.reqStatus}"
        )
      )

    refreshRequestsList()

    val completeIdField = new TextField { promptText = "Request ID to complete" }
    val completeStatus = new Label("")
    val refreshRequestButton = new Button("Refresh Requests")
    refreshRequestButton.onAction = _ =>
      refreshRequestsList()
    val completeRequestButton = new Button("Mark Completed")
    completeRequestButton.onAction = _ =>
      completeIdField.text.value.toLongOption match
        case Some(id) =>
          if requestRepo.completeRequest(id) then
            inventoryService.log(s"Request #$id completed and removed")
            refreshRequestsList()
            completeStatus.text = "Request marked completed."
          else
            completeStatus.text = "Request ID not found."
          completeIdField.clear()
        case None =>
          completeStatus.text = "ID must be a number."

    val requestsSection = new VBox(5,
      new Label("Requests"),
      requestsListView,
      refreshRequestButton,
      completeIdField,
      completeRequestButton,
      completeStatus
    )

    // --- Navigation ---
    val backButton = new Button("Back to Dashboard")
    backButton.onAction = _ =>
      stage.scene = new Scene(buildCoordinatorScreen(coordinator), 650, 500)

    val root = new VBox(15,
      new Label("Inventory Management"),
      inventoryListView,
      addSection,
      removeSection,
      updateSection,
      requestsSection,
      backButton
    )
    root.padding = Insets(20)
    root

  // ==================== LOGS SCREEN ====================
  // ai-assisted: #6
  // why: I wasn't sure on how to create the logs part of the page.

  def buildLogsScreen(coordinator: PantryCoordinator): VBox =

    val logListView = new ListView(ObservableBuffer.from(inventoryService.getLogs))

    val refreshLogsButton = new Button("Refresh Logs")
    refreshLogsButton.onAction = _ =>
      logListView.items = ObservableBuffer.from(inventoryService.getLogs)

    val clearLogsButton = new Button("Clear Logs")
    clearLogsButton.onAction = _ =>
      inventoryService.clearLogs()
      logListView.items = ObservableBuffer.from(inventoryService.getLogs)

    val backButton = new Button("Back to Dashboard")
    backButton.onAction = _ =>
      stage.scene = new Scene(buildCoordinatorScreen(coordinator), 650, 500)

    val root = new VBox(10,
      new Label("Activity Log"),
      logListView,
      new HBox(10, refreshLogsButton, clearLogsButton),
      backButton
    )
    root.padding = Insets(20)
    root

  // ==================== REQUESTER SCREEN ====================

  def buildRequesterScreen(requester: Requester): VBox =

    val welcomeLabel = new Label(s"Welcome, ${requester.name} (Requester)")

    val foodNameField = new TextField { promptText = "Food name to request" }
    val quantityField = new TextField { promptText = "Quantity" }
    val requestStatus = new Label("")

    val submitRequestButton = new Button("Submit Request")
    submitRequestButton.onAction = _ =>
      quantityField.text.value.toIntOption match
        case Some(qty) =>
          val requestedFood = foodNameField.text.value.trim
          val matchingItem =
            inventory.getAllItems.find(
              _.name.equalsIgnoreCase(requestedFood)
            )
          matchingItem match
            case Some(item) =>
              val request = Request(
                (math.random() * 100000).toLong,
                requester.name,
                item.name,
                qty
              )
              requestRepo.addRequest(request)
              requestStatus.text =
                s"Request submitted: $qty x ${item.name}"
              inventoryService.log(
                s"Request submitted by ${requester.name}: $qty x ${item.name}"
              )
              foodNameField.clear()
              quantityField.clear()
            case None =>
              requestStatus.text =
                s"$requestedFood is not available in inventory."
              inventoryService.log(
                s"Request FAILED — ${requestedFood} not found in inventory"
              )
        case None =>
          requestStatus.text = "Quantity must be a number."

    val logoutButton = new Button("Logout")
    logoutButton.onAction = _ =>
      loggedInUser = None
      stage.scene = new Scene(buildLoginScreen(), 650, 500)

    val root = new VBox(15,
      welcomeLabel,
      new Label("Make a Request"),
      foodNameField, quantityField, submitRequestButton, requestStatus,
      logoutButton
    )
    root.padding = Insets(20)
    root