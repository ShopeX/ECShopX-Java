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

package cn.shopex.ecshopx.shuyun.api.callback.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；数云线下权益创建回调请求体（**原始 JSON body**）。
 *
 * <p>**benefitId 不由入参决定**：按 benefitName（trim 后）在 kaquan_discount_cards 中查
 * {@code company_id + title + kq_status=0}，命中唯一行后 **benefitId = 本地 card_id**；
 * 无命中 → NO_MATCHING_COUPON_TEMPLATE，多命中 → AMBIGUOUS_COUPON_TEMPLATE_MATCH。
 *
 * <p>时间字段接受三种写法：**纯数字 Unix 秒**、ISO_LOCAL_DATE_TIME（`2026-12-08T10:00:00`）、
 * `yyyy-MM-dd HH:mm:ss`（均按系统时区换算）。startTime/endTime 必填且可解析；
 * getStartTime/getEndTime 可选（不可解析时写 null，不报错）。
 *
 * <p>conditionGroup / limitShops / limitCustomers / actionType / actionValue / quantity /
 * canGiftGiving / limitExchangeNum **按原样收集为 JSON blob** 落库（不做字段级校验）；
 * 其中 limitShops[].platCode 还参与租户识别。
 */
@Schema(
		name = "ShuyunOfflineBenefitCreateBody",
		description = "数云线下权益创建 JSON（benefitName + startTime/endTime；benefitId 由本地券模板反查）")
public class ShuyunOfflineBenefitCreateBodyDoc {

	@Schema(description = "数云应用 ID（租户识别第二优先级，query appId 优先）", example = "sy-app-001")
	public String appId;

	@Schema(description = "平台编码（appId 缺失时按启用配置匹配；多条 → 403 AMBIGUOUS_PLAT_CODE）", example = "TMALL")
	public String platCode;

	@Schema(
			description = "权益名称（**必填**；trim 后须唯一匹配本地券模板 title 且 kq_status=0，"
					+ "否则 422 NO_MATCHING_COUPON_TEMPLATE / AMBIGUOUS_COUPON_TEMPLATE_MATCH）",
			example = "门店满减券")
	public String benefitName;

	@Schema(
			description = "生效开始时间（**必填**；Unix 秒 / ISO 日期时间 / yyyy-MM-dd HH:mm:ss）",
			example = "2026-12-08 00:00:00")
	public Object startTime;

	@Schema(
			description = "生效结束时间（**必填**；格式同 startTime；不可解析 → 422 invalid startTime or endTime）",
			example = "2026-12-31 23:59:59")
	public Object endTime;

	@Schema(description = "领取开始时间（可选；不可解析时落 null，不报错）", example = "2026-12-08 00:00:00")
	public Object getStartTime;

	@Schema(description = "领取结束时间（可选；不可解析时落 null，不报错）", example = "2026-12-30 23:59:59")
	public Object getEndTime;

	@Schema(description = "数云客户/品牌标识（可选，非 null 时写入 client_id）", example = "client-001")
	public String clientId;

	@Schema(description = "条件组（**原样存入 condition_limits_json**，不做字段校验）", example = "{\"op\":\"and\",\"rules\":[]}")
	public Map<String, Object> conditionGroup;

	@Schema(
			description = "限定门店（原样存入 blob；**顶层无 platCode 时其 platCode 参与租户识别**）",
			example = "[{\"platCode\":\"TMALL\",\"shopCode\":\"S001\"}]")
	public List<Map<String, Object>> limitShops;

	@Schema(description = "限定人群（原样存入 blob）", example = "[\"102\",\"103\"]")
	public List<Object> limitCustomers;

	@Schema(description = "权益动作类型（原样存入 blob）", example = "coupon")
	public Object actionType;

	@Schema(description = "权益动作值（原样存入 blob）", example = "10")
	public Object actionValue;

	@Schema(description = "发放数量（原样存入 blob）", example = "1")
	public Object quantity;

	@Schema(description = "是否可转赠（原样存入 blob）", example = "false")
	public Object canGiftGiving;

	@Schema(description = "限兑换次数（原样存入 blob）", example = "1")
	public Object limitExchangeNum;
}