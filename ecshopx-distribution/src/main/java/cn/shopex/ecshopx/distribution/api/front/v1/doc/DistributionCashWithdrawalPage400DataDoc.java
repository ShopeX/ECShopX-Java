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
 * 仅 OpenAPI 文档；分页参数失败 data（HTTP 200 嵌入 400，BadRequestException → DINGO_400，无 code 键；MessageSource 多语言）。文案：分页参数错误（page 缺失/非纯数字/超 int/<1）/ 每页最多查询50条数据（pageSize 缺失/非纯数字/<1/>50）。
 */
@Schema(name = "DistributionCashWithdrawalPage400Data")
public class DistributionCashWithdrawalPage400DataDoc {

	@Schema(description = "错误文案（二种，多语言）", example = "分页参数错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 400", example = "400")
	public Integer status_code;
}
