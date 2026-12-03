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
 * 仅 OpenAPI 文档；会员任务详情行（MemberTaskDetailService.toDetailResponse，恒 21 键，编辑回显对齐保存体）。
 * 查无 → ResourceException(「任务不存在」, 嵌入 404)（HTTP 仍 200）。
 */
@Schema(name = "PromotionsMemberTaskDetailRow")
public class PromotionsMemberTaskDetailRowDoc {

	@Schema(description = "任务 ID", example = "1")
	public Long task_id;

	@Schema(description = "配置乐观锁版本（null → 1）", example = "1")
	public Long config_version;

	@Schema(description = "展示态（计算）：expired/draft/pending_start/in_progress（同列表规则）", example = "draft")
	public String display_status;

	@Schema(description = "任务名称", example = "首单奖励")
	public String name;

	@Schema(description = "一级类型码（null → \"\"）", example = "newcomer")
	public String type_category;

	@Schema(description = "二级类型码（null → \"\"）", example = "first_order")
	public String type_detail;

	@Schema(description = "中文标签（一级 / 二级拼接；未知码原样）", example = "新人任务 / 完成首单")
	public String type_label;

	@Schema(description = "奖励数组（同列表：points 2 键 / coupon 2-3 键）")
	public java.util.List<PromotionsMemberTaskRewardDoc> rewards;

	@Schema(description = "开始时间（Unix 秒；0/null → null）", example = "1765296000")
	public Integer begin_time;

	@Schema(description = "结束时间（Unix 秒；0/null → null）", example = "1765555200")
	public Integer end_time;

	@Schema(description = "开始时间文本（yyyy-MM-dd HH:mm:ss 系统时区；0 → \"\"）", example = "2026-12-10 00:00:00")
	public String begin_time_text;

	@Schema(description = "结束时间文本（同上）", example = "2026-12-13 00:00:00")
	public String end_time_text;

	@Schema(description = "任务频次（once/cycle；可 null）", example = "once")
	public String frequency_type;

	@Schema(description = "周期单位（daily/weekly/monthly；once → null）", example = "null")
	public String frequency_period;

	@Schema(description = "参与人群（unlimited/visible/hidden；可 null）", example = "unlimited")
	public String audience_mode;

	@Schema(description = "人群标签 ID（DB JSON 解析正整数数组；空/非法 → []）")
	public java.util.List<Long> audience_tag_ids;

	@Schema(description = "标签组合（intersection/union；unlimited → null）", example = "null")
	public String audience_tag_combine;

	@Schema(description = "任务规则说明", example = "完成首笔订单即可领取奖励")
	public String task_rule;

	@Schema(description = "奖励配置（**DB JSON 解析为对象**；空/非法 → {}；键 {points?,coupon_id?}）")
	public Object reward_config;

	@Schema(description = "规则配置（DB JSON 解析 + **非空时附加 category_list/distributor_list/item_list 回显**；空 → {} 不附加）")
	public PromotionsMemberTaskRuleConfigDoc rule_config;

	@Schema(description = "跳转页面（可 null）", example = "pages/index")
	public String jump_page;
}
