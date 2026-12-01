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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；疫情登记导出真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin EpidemicItemsController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」（JWT 属性缺失）；
 * 真实 400（BadRequest）：「company_id 缺失或无效」/「店铺参数错误」（distributor_id 非数字）；
 * 真实 422（Resource）：「导出有误,暂无数据导出」（count≤0）/「导出有误，当前导出数据为 {count} 条，最高导出 15000 条数据」（count>15000）；
 * @Activated(goods.epidemicRegister.export) 失败亦走默认分支 → 真实 422 plain（嵌入 500+业务码不体现）。
 */
@Schema(
		name = "GoodsEpidemicRegisterExportPlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsEpidemicRegisterExportPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数/JWT company_id / 401 未登录 / 422 导出校验与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案（company_id 缺失或无效 / 店铺参数错误 / 未登录 / 导出有误,暂无数据导出 /"
					+ " 导出有误，当前导出数据为 N 条，最高导出 15000 条数据 / 您没有操作权限【goods.epidemicRegister.export】 / 未激活 等）",
			example = "导出有误,暂无数据导出")
	public String msg;
}