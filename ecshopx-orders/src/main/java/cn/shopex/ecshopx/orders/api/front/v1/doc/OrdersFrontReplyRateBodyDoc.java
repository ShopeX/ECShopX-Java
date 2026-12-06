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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 评价回复请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：WxappTradeRateController.replyRate → WxappTradeRateReplyRateService.replyRate:47-146。
 * 读取 3 用户键：rate_id（必填正 Long 解析；缺失/空白/非 Long → 400 参数异常）、
 * content（必填非空；缺失/空串 → 400 评论不能为空！；content_len=UTF-8 字节数）、
 * operator_id（可选；**键存在且非 null → seller 分支**：先 UPDATE trade_rate.is_reply=true〔0 行 → 422 未查询到更新数据〕
 * 再插 role=seller 回复，user_id/unionid 置 null；非 Long → 400 参数异常；
 * 缺省 → buyer 分支：role=buyer，user_id/unionid 取 claims，**不更新 is_reply**）。
 * company_id/user_id/unionid 由 claims 覆写（ids≤0 → 真实 401）。
 */
@Schema(name = "OrdersFrontReplyRateBody", description = "评价回复入参（rate_id/content 必填；operator_id 出现走 seller 分支；query/body 等价合并，body 优先）")
public class OrdersFrontReplyRateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "评价自增 ID（**必填**；缺失/空白/非 Long → 嵌入 400 参数异常；seller 分支查无 → 422 未查询到更新数据）",
			example = "1")
	public Object rate_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "回复内容（**必填**；缺失/空串 → 嵌入 400 评论不能为空！；原样存储，content_len=UTF-8 字节数）",
			example = "感谢支持！")
	public Object content;

	@Schema(
			description = "卖家操作员 ID（可选；**键存在且非 null → seller 分支**：UPDATE trade_rate.is_reply=true + role=seller 回复，"
					+ "user_id/unionid 置 null；非 Long → 400 参数异常；缺省 → buyer 分支且不更新 is_reply）",
			example = "1")
	public Object operator_id;
}