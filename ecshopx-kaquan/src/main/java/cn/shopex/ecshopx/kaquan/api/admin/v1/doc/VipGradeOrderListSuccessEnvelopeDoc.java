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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取会员卡购买记录成功信封（标准 ApiResult，VipGradeController.listDataVipGradeOrder）。
 * data 固定 {total_count, list, datapass_block}：total_count 为 DONE 订单过滤后总数；
 * datapass_block 为 x-datapass-block 解析值回显（query/form → URI 模板变量 → request 属性 → 0）；
 * truthy（非 0/非 false/非空）时 list 行 mobile 脱敏。只读（@DataPass 授权通过时写审计日志）。
 */
@Schema(name = "VipGradeOrderListSuccessEnvelope")
public class VipGradeOrderListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "购买记录结果")
	public VipGradeOrderListDataDoc data;

	@Schema(name = "VipGradeOrderListData")
	public static class VipGradeOrderListDataDoc {

		@Schema(description = "过滤后总条数", example = "1")
		public Integer total_count;

		@Schema(description = "购买记录行（无数据时空数组）")
		public List<VipGradeOrderListRowDoc> list;

		@Schema(description = "x-datapass-block 解析值回显（query/form → URI 模板变量 → request 属性 → 0；truthy 时 mobile 已脱敏）", example = "0")
		public Object datapass_block;
	}
}