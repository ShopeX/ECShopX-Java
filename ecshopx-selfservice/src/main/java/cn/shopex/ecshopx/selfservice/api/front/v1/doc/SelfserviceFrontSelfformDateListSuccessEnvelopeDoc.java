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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；自助表单日期列表成功信封（**标准 ApiResult**，selfservice front
 * FormTemplateController.getRecordDateList → UserDailyRecordDateListService.getRecordDateList）。
 *
 * <p>data 恒 2 键 {list, total_count}；**total_count 为 long**（去重日期数）。
 * list 元素恒 2 键 {record_date(yyyyMMdd 整数), record_date_str(yyyy-MM-dd)}，按 record_date 倒序。
 *
 * <p>**三条空列表分支**（均返回 list=[]、total_count=0）：
 * claims 无有效 user_id（此时不解析 page/pageSize，也不查库）；去重日期数为 0；分页越界。
 *
 * <p>筛选：company_id 取 claims/公司解析；temp_id 由 Redis {@code settingPhysical:{companyId}} 的
 * temp_id 决定，**form_type 必须恰为 "physical"**，否则 temp_id=0（缓存缺失/非法同样为 0）；
 * user_id 恒为认证会员。
 *
 * <p>副作用：无（只读 SELECT + Redis 读）。
 */
@Schema(
		name = "SelfserviceFrontSelfformDateListSuccessEnvelope",
		description = "自助表单日期列表成功信封（标准 ApiResult；data={list,total_count}）")
public class SelfserviceFrontSelfformDateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "日期分页数据（恒 2 键）")
	public SelfserviceFrontSelfformDateListDataDoc data;

	@Schema(name = "SelfserviceFrontSelfformDateListData", description = "日期分页数据（2 键）")
	public static class SelfserviceFrontSelfformDateListDataDoc {

		@Schema(description = "当页日期（record_date 倒序；无命中/未登录/分页越界 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "去重后的记录日期"),
				schema = @Schema(
						implementation =
								SelfserviceFrontSelfformDateListSuccessEnvelopeDoc
										.SelfserviceFrontSelfformDateListRowDoc.class))
		public List<SelfserviceFrontSelfformDateListRowDoc> list;

		@Schema(description = "去重日期总数（**long**；不受分页影响）", example = "2")
		public Long total_count;
	}

	@Schema(name = "SelfserviceFrontSelfformDateListRow", description = "记录日期行（恒 2 键）")
	public static class SelfserviceFrontSelfformDateListRowDoc {

		@Schema(description = "记录日期（**yyyyMMdd 整数**，DB 原值）", example = "20261207")
		public Integer record_date;

		@Schema(
				description = "记录日期文本（yyyy-MM-dd；由 record_date 左补零至 8 位解析，"
						+ "**非法日期抛嵌入 422「record_date 数据异常」**）",
				example = "2026-12-07")
		public String record_date_str;
	}
}