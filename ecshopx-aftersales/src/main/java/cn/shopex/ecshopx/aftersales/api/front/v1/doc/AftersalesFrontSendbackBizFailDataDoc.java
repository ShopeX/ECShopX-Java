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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；回寄业务失败 data（ResourceException → 嵌入 422；HTTP 仍 200）。
 * 文案：没有售后信息（无行/多行/主表更新 0 行）/ 不需要回寄货品（ONLY_REFUND）/ 您已提交回寄信息，请勿重复提交（progress≠1）/ 售后单数据异常（progress 非数字/序列化失败/提交后重载 null）/ 未查询到更新数据（明细更新 0 行）。
 */
@Schema(name = "AftersalesFrontSendbackBizFailData")
public class AftersalesFrontSendbackBizFailDataDoc {

	@Schema(description = "错误文案（五种固定）", example = "您已提交回寄信息，请勿重复提交")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
