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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；店铺入驻列表成功信封（标准 ApiResult，HfpayEnterapplyController.getApplyList）。
 * 证据：{@code HfpayEnterapplyReadService.getApplyList}——data 恒 2 键 total_count/list；
 * total_count 为 JOIN 计数（int）；无命中 list=[]、total_count=0。
 * 过滤：company_id + apply_type IN ('1','2','3') 固定；name → distributor.name LIKE；
 * province/city/area → distributor 列 eq；distributor_id → distributor.distributor_id eq；
 * pageSize>0 → LIMIT pageSize OFFSET (max(page,1)-1)*pageSize；pageSize≤0 → 不分页全量。
 */
@Schema(name = "HfpayEnterapplyGetListSuccessEnvelope")
public class HfpayEnterapplyGetListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public HfpayEnterapplyGetListDataDoc data;

	@Schema(name = "HfpayEnterapplyGetListData")
	public static class HfpayEnterapplyGetListDataDoc {

		@Schema(description = "总条数（int；无命中 0）", example = "1")
		public Integer total_count;

		@Schema(description = "入驻列表行（hfpay_enterapply_id 倒序；见 HfpayEnterapplyGetListRow；无命中 []）")
		public List<HfpayEnterapplyGetListRowDoc> list;
	}
}