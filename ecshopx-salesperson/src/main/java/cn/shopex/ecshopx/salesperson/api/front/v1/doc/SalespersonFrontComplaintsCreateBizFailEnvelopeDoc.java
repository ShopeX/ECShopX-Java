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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提交投诉导购员**校验失败**信封（**HTTP 仍 200**，
 * {@code {"data":{message,status_code:422}}}，无 errors）。
 *
 * <p>**两条来源不同的 422**：
 * <ul>
 *   <li>**投诉内容不能为空** —— 控制器 {@code dingoValidation422} **直接构造响应**（不抛异常）</li>
 *   <li>**投诉内容不能超过255个字符** —— BadRequestException + 方法级 {@code badRequest=DINGO_422}</li>
 *   <li>**获取导购员信息失败** —— 无 is_bind=true 的企微绑定关系</li>
 *   <li>**获取导购员信息失败！**（**带感叹号，与上一条不同**）—— 绑定到的导购行查无
 *       （type=shopping_guide 且 is_valid=true）</li>
 *   <li>**投诉失败,请稍后重试** —— INSERT 影响行数 ≤0 / 无自增 ID / 回读为空（事务回滚）</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontComplaintsCreateBizFailEnvelope",
		description = "提交投诉校验/业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontComplaintsCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontComplaintsCreateBizFailDataDoc data;

	@Schema(name = "SalespersonFrontComplaintsCreateBizFailData")
	public static class SalespersonFrontComplaintsCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "投诉内容不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}