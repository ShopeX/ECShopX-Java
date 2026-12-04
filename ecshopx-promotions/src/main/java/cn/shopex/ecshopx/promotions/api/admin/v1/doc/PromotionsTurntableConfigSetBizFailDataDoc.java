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
 * 仅 OpenAPI 文档；大转盘配置保存业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsTurntableConfigSetBizFailData")
public class PromotionsTurntableConfigSetBizFailDataDoc {

	@Schema(
			description =
					"错误文案：请检查配置，必填项不能为空（prize_data/时间/limit/cost_value/config_version 缺失类统一折叠，本地化）/"
							+ " 奖项数据格式错误（非法 JSON/非数组/元素非对象）/ 开始或结束时间格式错误（时间或 cost_value 非数字）/"
							+ " 错误，开始时间不能大于等于结束时间 / 结束时间必须大于当前时间 / 抽奖消耗积分必须大于0 / 数值字段格式错误（created/updated 非数字）/"
							+ " limit_total 须为非负整数・limit_day 须为非负整数・每日次数不得大于总次数（硬编码，可「; 」连接）/"
							+ " 奖项[i]: name 不超过5字・type 非法・probability 须在 0～100・points 的 value 必须大于 0・dailyStock 须为非负整数・"
							+ "概率之和不得大于 100（硬编码 schema 范围类，「; 」连接）/ 活动ID格式错误 / 未查询到更新数据 /"
							+ " 活动已结束，不可编辑（编辑且 now≥库内 end）/ 活动配置已被他人修改，请刷新后重试（版本不等或 UPDATE 0 行）",
			example = "活动配置已被他人修改，请刷新后重试")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
