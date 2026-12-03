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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存注册积分业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsRegisterPointSaveBizFailData")
public class PromotionsRegisterPointSaveBizFailDataDoc {

	@Schema(description = "错误文案（硬编码中文）：注册赠送积分必须为整数（point null/bool/空白/小数/非法字符串）/ 注册返上级积分必须为整数（rebate 同条件）/"
			+ " 注册积分配置保存失败（JSON 序列化异常或 Redis SET DataAccessException）",
			example = "注册赠送积分必须为整数")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}