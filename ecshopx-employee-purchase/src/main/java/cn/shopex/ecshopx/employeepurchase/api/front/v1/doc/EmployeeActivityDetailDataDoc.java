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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；内购活动详情 data（FrontActivityDetailService.getActivityDetail，9 固定键）。
 * 按 company_id+activity_id 精确查 employee_purchase_activities（LIMIT 1）；不校验活动 status/时间窗/企业参与。
 */
@Schema(name = "EmployeeActivityDetailData", description = "内购活动详情（9 固定键）")
public class EmployeeActivityDetailDataDoc {

	@Schema(description = "活动 id（String.valueOf 字符串化）", example = "5")
	public String activity_id;

	@Schema(description = "活动名", example = "员工内购节")
	public String name;

	@Schema(description = "活动标题", example = "内购专场")
	public String title;

	@Schema(description = "活动首页模版 id（null → 0）", example = "0")
	public Long pages_template_id;

	@Schema(description = "活动分享图片（DB 原样，可 null）", nullable = true)
	public String share_pic;

	@Schema(description = "活动图片（DB 原样，可 null）", nullable = true)
	public String pic;

	@Schema(description = "购买方式（cash/prepaid_point；旧活动可 null）", example = "cash", nullable = true)
	public String purchase_mode;

	@Schema(description = "模式文案（PurchaseModeSupport.desc：cash→现金/prepaid_point→预充点数/其他→空串）", example = "现金")
	public String purchase_mode_desc;

	@Schema(description = "亲友可参与（0/1；prepaid_point 恒 0，否则 if_relative_join true→1）", example = "1")
	public Integer if_relative_join;
}