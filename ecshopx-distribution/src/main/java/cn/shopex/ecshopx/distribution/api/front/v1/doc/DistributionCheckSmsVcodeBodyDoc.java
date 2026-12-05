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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；验证短信验证码 JSON 请求体（@FlexibleBody required=false Map，读取固定 2 键）。证据：DistributorController.checkSmsVcode（String.valueOf+trim）。双缺 → validation.required，×2；单缺 ×1。
 */
@Schema(name = "DistributionCheckSmsVcodeBody")
public class DistributionCheckSmsVcodeBodyDoc {

	@Schema(description = "店铺 id（>0 显式查找；0/非法 → 默认店/总店兜底；缺失 → 422）", example = "1")
	public String distributor_id;

	@Schema(description = "短信验证码（6 位；与 Redis distributor-bind:company{id}:{mobile} trim 精确匹配；缺失 → 422）", example = "123456")
	public String vcode;
}
