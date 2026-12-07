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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新推广员请求体（popularize front PromoterController.updatePromoterInfo，
 * {@code @FlexibleBody(required = false) Map}）。
 *
 * <p>证据：控制器 {@code input = FlexibleHttpServletParameterMap.toObjectMap(request)} 后
 * {@code input.putAll(body)} —— **同名 body 键覆盖 query 键**（与 admin 侧「query 优先」相反）。
 * 非 JSON Content-Type 时 {@code FlexibleBodyMethodArgumentResolver.readBody} 走
 * {@code toObjectMap}（form-urlencoded / multipart 字段并入 query），required=false 不抛「请求体不能为空」。
 *
 * <p>服务 {@code PromoterUpdateInfoService.updatePromoterInfo} **只读以下 6 键**，其余键（含
 * {@code toObjectMap} 注入的 distributor_id/distributorIds）被忽略：
 * alipay_name / brief / shop_pic / alipay_account / shop_name 经
 * {@code PopularizeTaskBrokerageCountListQueryService.nonEmptyFilterObject} 判真后
 * {@code String.valueOf(raw).trim()} 落库；shop_status 仅判真作开关（**取值不参与写入**，
 * 目标状态在服务内硬编码 "2"）。
 */
@Schema(
		name = "PopularizeFrontUpdatePromoterBody",
		description = "更新推广员请求体（6 键；同名 body 覆盖 query；非 JSON CT 时 form/multipart 字段并入 query）")
public class PopularizeFrontUpdatePromoterBodyDoc {

	@Schema(
			description =
					"提现支付宝姓名（可选；判真后 String.valueOf().trim() 写 alipay_name 列；"
							+ "null/false/数字 0/空白串/\"0\"/\"0.0\" 视为未提供，不写该列）",
			example = "张三")
	public Object alipay_name;

	@Schema(
			description = "推广店铺描述（可选；判真后 trim 写 brief 列；假值同上跳过）",
			example = "好物精选，欢迎选购")
	public Object brief;

	@Schema(
			description = "推广店铺封面图 URL（可选；判真后 trim 写 shop_pic 列；假值同上跳过）",
			example = "https://cdn.example.com/shop-cover.jpg")
	public Object shop_pic;

	@Schema(
			description = "提现支付宝账号（可选；判真后 trim 写 alipay_account 列；假值同上跳过）",
			example = "zhangsan@example.com")
	public Object alipay_account;

	@Schema(
			description = "自定义店铺名称（可选；判真后 trim 写 shop_name 列；假值同上跳过）",
			example = "张三的小店")
	public Object shop_name;

	@Schema(
			description =
					"开店申请开关（可选；**仅判真，取值不参与写入**）。判真即调用 "
							+ "PromoterShopStatusUpdateService.updatePromoterShop(companyId, 本人 userId, \"2\", null)，"
							+ "把 shop_status 置 2（申请中）；null/false/数字 0/空白串/\"0\"/\"0.0\" 不触发。"
							+ "该分支要求 company_id+user_id+is_promoter=1+disabled=0 命中推广员行，否则嵌入 422「当前推广员无权限」；"
							+ "目标 2 且当前 shop_status 已为 1（已开店）→ 直接返回不写库",
			example = "1")
	public Object shop_status;
}