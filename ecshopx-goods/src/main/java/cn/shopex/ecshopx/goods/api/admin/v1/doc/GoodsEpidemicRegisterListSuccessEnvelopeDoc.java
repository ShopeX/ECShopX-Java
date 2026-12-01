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
import java.util.List;

/**
 * 仅 OpenAPI 文档；疫情登记列表成功信封（标准 ApiResult，EpidemicItemsController.epidemicRegisterList）。
 * 证据：{@code EpidemicRegisterListService.buildAndList}——data 恒 2 键 total_count（Long）+ list；total=0 → {total_count:0,list:[]}。
 * 行 8 固定键 + 1 条件键 distributor_name（仅 distributor_id 非空且查到店铺名时出现）。
 * created 为 Unix 秒按 yyyy-MM-dd HH:mm:ss（Asia/Shanghai）格式化字符串（null → null）。
 * datapass 开启（X-Datapass-Block 头/x-datapass-block query 真值）时 name 脱敏（保留末字，前缀 *）、
 * mobile 脱敏（前 3 位 + ****** + 第 10 位起）。
 */
@Schema(name = "GoodsEpidemicRegisterListSuccessEnvelope")
public class GoodsEpidemicRegisterListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public GoodsEpidemicRegisterListDataDoc data;

	@Schema(name = "GoodsEpidemicRegisterListData")
	public static class GoodsEpidemicRegisterListDataDoc {

		@Schema(description = "总条数（Long；无命中恒 0）", example = "1")
		public Long total_count;

		@Schema(description = "疫情登记行（无命中恒 []）")
		public List<GoodsEpidemicRegisterListRowDoc> list;
	}

	@Schema(name = "GoodsEpidemicRegisterListRow", description = "疫情登记行（8 固定键 + 条件键 distributor_name）")
	public static class GoodsEpidemicRegisterListRowDoc {

		@Schema(description = "登记记录 ID", example = "1")
		public Long id;

		@Schema(description = "订单 ID", example = "1001")
		public Long order_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "公司 ID（Integer）", example = "1")
		public Integer company_id;

		@Schema(description = "店铺 ID（可 null）", example = "0", nullable = true)
		public Long distributor_id;

		@Schema(description = "登记姓名（datapass 开启时脱敏：保留末字，其余 *；单字不变）", example = "张三")
		public String name;

		@Schema(description = "手机号（datapass 开启时脱敏：前 3 位 + ****** + 第 10 位起；长度<3 → 原值+******；3..9 → 前 3 位+******）",
				example = "13800000000")
		public String mobile;

		@Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss，Asia/Shanghai；可 null）", example = "2026-01-01 10:00:00", nullable = true)
		public String created;

		@Schema(description = "店铺名称（**条件键**：仅 distributor_id 非空且查到店铺名时出现）", example = "旗舰店")
		public String distributor_name;
	}
}