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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；协议发布时间 data（恒 1 键 update_time；privacy 与 member_register 的 update_time 取最大；均 0 → **Integer 0**，否则 Long）。
 */
@Schema(name = "CompanysProtocolUpdateTimeData")
public class CompanysProtocolUpdateTimeDataDoc {

	@Schema(description = "最新发布时间秒（均无 → 0）", example = "0")
	public Object update_time;
}
