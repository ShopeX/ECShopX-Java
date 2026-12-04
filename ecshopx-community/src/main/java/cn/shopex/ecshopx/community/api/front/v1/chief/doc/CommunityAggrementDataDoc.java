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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长协议与说明 data（恒 2 键 aggrement/explanation，String.valueOf 规范化；null → 空串）。
 * 来源 Redis community_setting:{companyId}_{distributorId}（**aggrement 拼写原样**）；无配置 → 双空串。
 */
@Schema(name = "CommunityAggrementData")
public class CommunityAggrementDataDoc {

	@Schema(description = "团长协议（**拼写原样 aggrement**；null → 空串）", example = "")
	public String aggrement;

	@Schema(description = "团长说明（null → 空串）", example = "")
	public String explanation;
}
