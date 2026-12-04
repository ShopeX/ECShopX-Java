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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；activity_id 缺失/非法/intval 解析为 0 时的 data（恒 2 键空列表；**仍算成功 200**）。
 */
@Schema(name = "SelfserviceRegistrationActivityInfoEmpty")
public class SelfserviceRegistrationActivityInfoEmptyDoc {

	@Schema(description = "恒 []")
	public java.util.List<Object> enterprise_list;

	@Schema(description = "恒 []")
	public java.util.List<Object> distributor_list;
}
