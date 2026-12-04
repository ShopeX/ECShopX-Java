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
 * 仅 OpenAPI 文档；获取售后原因列表成功信封（标准 ApiResult；**data 直接为字符串数组**）。
 * Redis key：lang=zh → aftersalesreason_{companyId}；其他 → aftersalesreason_{lang}{companyId}。
 * 无值/空白/"null"/"0"/空数组 → **front 缺省 4条**（物流破损/产品描述与实物不符/质量问题/皮肤过敏）；非数组/含非文本元素/非法 JSON → []。只读无副作用。
 */
@Schema(name = "AftersalesFrontReasonListSuccessEnvelope")
public class AftersalesFrontReasonListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "原因字符串数组（配置值或缺省 4 条或 []）", example = "[\"物流破损\",\"产品描述与实物不符\",\"质量问题\",\"皮肤过敏\"]")
	public java.util.List<String> data;
}
