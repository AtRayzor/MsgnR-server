package dev.timray.messager.data

import dev.timray.messager.data.remote.contracts.messages.SendMessageRequestParams
import dev.timray.messager.services.data.serialization.messageRJson
import dev.timray.messager.utils.toUrlSafeBase64
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

class ContractSerializationTests :
    ShouldSpec({
        context("SendMessageRequestParams") {
            should("serialize according to the correct configurations.") {
                val idempotencyId = testId1.toUrlSafeBase64()
                val senderId = testId2.toUrlSafeBase64()
                val conversationId = testId3.toUrlSafeBase64()
                val sentAt = 1796591098L
                val model: SendMessageRequestParams =
                    SendMessageRequestParams.New(
                        idempotencyId = idempotencyId,
                        conversationId = conversationId,
                        senderId = senderId,
                        sentAt = sentAt,
                        parentId = null,
                    )
                val expected =
                    $$"""{"$type":"New","idempotencyId":"$$idempotencyId","conversationId":"$$conversationId","senderId":"$$senderId","sentAt":$$sentAt}"""

                val json = messageRJson.encodeToString(model)
                json shouldBe expected
            }
        }
    }) {
    private companion object {
        val testId1 = Uuid.parse("cfecc35d-2cfd-4234-bf50-769cd4752768")
        val testId2 = Uuid.parse("cdaadb34-5d95-42f3-bb9c-d070be4dddc6")
        val testId3 = Uuid.parse("61ae5d8e-7446-4f96-95ad-6502b5eb5c68")
    }
}
