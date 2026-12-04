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
 * 仅 OpenAPI 文档；秒杀状态业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsSeckillUpdateStatusBizFailData")
public class PromotionsSeckillUpdateStatusBizFailDataDoc {

	@Schema(description = "错误文案（本地化）：秒杀活动 ID 必填（缺失/非数字/≤0，Controller 与 Service 双重校验）/"
			+ " 未查询到更新数据（id+company 查无 / UPDATE 0 行）",
			example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
