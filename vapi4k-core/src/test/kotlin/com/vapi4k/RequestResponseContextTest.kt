/*
 * Copyright © 2024 Matthew Ambrose
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and limitations under the License.
 *
 */

package com.vapi4k

import com.pambrose.common.json.parseJson
import com.vapi4k.common.AssistantId.Companion.toAssistantId
import com.vapi4k.common.SessionId.Companion.toSessionId
import com.vapi4k.dsl.vapi4k.InboundCallApplicationImpl
import com.vapi4k.server.RequestContextImpl
import com.vapi4k.server.ResponseContextImpl
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import kotlin.time.Duration.Companion.milliseconds

class RequestResponseContextTest : StringSpec() {
  private val requestContext =
    RequestContextImpl(
      application = InboundCallApplicationImpl(),
      request = """{"message":{"type":"assistant-request"}}""".parseJson(),
      sessionId = "test-session".toSessionId(),
      assistantId = "test-assistant".toAssistantId(),
    )

  private val responseContext =
    ResponseContextImpl(
      requestContext = requestContext,
      response = """{"assistantId":"abc"}""".parseJson(),
      elapsedTime = 5.milliseconds,
    )

  init {
    "RequestContext toString identifies itself as a request context" {
      requestContext.toString() shouldStartWith "RequestContext:\n"
    }

    "RequestContext toString labels its payload as the request" {
      val text = requestContext.toString()
      text shouldContain "\nRequest:\n"
      text shouldNotContain "\nResponse:\n"
    }

    "ResponseContext toString identifies itself as a response context" {
      responseContext.toString() shouldStartWith "ResponseContext:\n"
    }
  }
}
