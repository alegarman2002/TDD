Feature: Registro de pedidos
  Como tienda quiero gestionar los pedidos de mis usuarios
  para que avancen por sus estados sin saltarse ninguno.

  Background:
    Given un usuario con id 1 llamado "Ana" "García"

  Scenario: Un pedido nuevo empieza en borrador
    When el usuario 1 crea un pedido de 50.0 euros
    Then el pedido está en estado "DRAFT"

  Scenario Outline: El pedido avanza por sus estados
    Given un pedido en estado "<actual>"
    When avanzo el pedido
    Then el pedido está en estado "<siguiente>"

    Examples:
      | actual     | siguiente  |
      | DRAFT      | PROCESSED  |
      | PROCESSED  | DISPATCHED |
      | DISPATCHED | DELIVERED  |

  Scenario: Un pedido entregado no puede cambiar de estado
    Given un pedido en estado "DELIVERED"
    When avanzo el pedido
    Then se rechaza con el mensaje "Order 1 is already DELIVERED and cannot change its status"
    And el pedido está en estado "DELIVERED"

  Scenario: No se puede saltar un estado
    Given un pedido en estado "DRAFT"
    When cambio el pedido al estado "DISPATCHED"
    Then se rechaza con el mensaje "Order 1 cannot move from DRAFT to DISPATCHED: the next status is PROCESSED"
    And el pedido está en estado "DRAFT"

  Scenario: No se puede retroceder de estado
    Given un pedido en estado "DISPATCHED"
    When cambio el pedido al estado "PROCESSED"
    Then se rechaza con el mensaje "Order 1 cannot move from DISPATCHED to PROCESSED: the next status is DELIVERED"

  Scenario: Solo se pueden crear pedidos de usuarios existentes
    When el usuario 99 crea un pedido de 50.0 euros
    Then se rechaza con el mensaje "User with id 99 does not exist"

  Scenario: El precio tiene que ser mayor que 0
    When el usuario 1 crea un pedido de 0 euros
    Then se rechaza con el mensaje "Order price must be greater than 0 but was 0"
