/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package models.arrival

import cats.Order
import models.MessageStatus
import play.api.libs.json.{Reads, __}

import java.time.LocalDateTime

case class ArrivalMessage(
    messageId: String,
    received: LocalDateTime,
    messageType: ArrivalMessageType,
    status: MessageStatus
)

object ArrivalMessage {

  implicit lazy val reads: Reads[ArrivalMessage] = {
    import play.api.libs.functional.syntax.*
    (__ \ "id")
      .read[String]
      .and((__ \ "received").read[LocalDateTime])
      .and((__ \ "type").read[ArrivalMessageType])
      .and((__ \ "status").read[MessageStatus])(ArrivalMessage.apply)
  }

  implicit val order: Order[ArrivalMessage] =
    Order.fromOrdering(Ordering.by[ArrivalMessage, LocalDateTime](_.received).reverse)

}
