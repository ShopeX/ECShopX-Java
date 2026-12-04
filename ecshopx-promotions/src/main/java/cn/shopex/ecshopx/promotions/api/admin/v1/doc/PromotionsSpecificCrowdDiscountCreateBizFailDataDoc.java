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
 * 仅 OpenAPI 文档；创建定向促销业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsSpecificCrowdDiscountCreateBizFailData")
public class PromotionsSpecificCrowdDiscountCreateBizFailDataDoc {

	@Schema(description = "错误文案：请选择针对人群（specific_id 缺失/非法/≤0）/ 请选择正确的针对人群（member_tag 查无，硬编码）/"
			+ " 指定周期时，开始时间和结束时间必填（cycle_type=2 且 start 缺失/0）/ 周期类型参数格式不正确 / 时间戳格式不正确 /"
			+ " 折扣参数格式不正确 / 周期内优惠折扣必须1-100的整数 / 周期内优惠限额必须为数字 / 周期内优惠限额格式不正确 / 优惠限额超出最大值 /"
			+ " 状态参数格式不正确（硬编码）/ 记录ID格式不正确（硬编码，id 转更新分支）/ 未查询到更新数据（转更新分支查无）",
			example = "请选择针对人群")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
