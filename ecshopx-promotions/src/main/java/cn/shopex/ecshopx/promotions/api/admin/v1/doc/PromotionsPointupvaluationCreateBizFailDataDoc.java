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
 * 仅 OpenAPI 文档；创建积分升值业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsPointupvaluationCreateBizFailData")
public class PromotionsPointupvaluationCreateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：活动名称必填 / 活动开始时间必填 / 活动结束时间必填 / 日期必填（trigger_condition 缺失/非对象）/"
							+ " 升值倍数必填 / 升值上限必填 / 应用场景必填 / 请至少选择一个适用会员 / 活动开始时间不能大于结束时间（原始字符串字典序）/"
							+ " 升值倍数格式不正确 / 升值倍数必须是大于1的整数（floor 后 ≤1）/ 时间格式不正确 / 数组参数格式不正确 /"
							+ " 触发条件须为 JSON 对象（trigger_time 非对象）/ 请选择日期（type 非法或对应字段缺失）/ 升值上限须为有效整数 /"
							+ " 活动创建后读取失败（回读 null）/ 数据异常（存储 JSON 解析失败，硬编码）",
			example = "升值倍数必须是大于1的整数")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}