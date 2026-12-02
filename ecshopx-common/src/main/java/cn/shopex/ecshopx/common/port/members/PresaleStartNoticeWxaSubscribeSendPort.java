/**
 * Copyright 2019-2026 ShopeX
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

package cn.shopex.ecshopx.common.port.members;

import java.util.Map;

/** Sends we-app subscribe payloads for presaleStartNotice (ECX-11314). */
public interface PresaleStartNoticeWxaSubscribeSendPort {

	/**
	 * @return {@code true} 表示已调用微信且 errcode=0；校验跳过或微信失败为 {@code false}
	 */
	boolean send(Map<String, Object> wxopenTemplatePayload, boolean forceFire);
}
