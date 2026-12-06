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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 发票列表成功信封（标准 ApiResult，front MembersController.getInvoiceList）。
 * 证据：{@code MemberInvoiceListService.getInvoiceList}——members_invoices 按 company_id+user_id 过滤，
 * **is_def 倒序 + created 倒序**（默认发票排前）；data 恒 2 键 total_count/list；行复用 MembersFrontInvoiceRow（13 键）。
 * 分页语义（parseAddressListPageParam/PageSizeParam 共用）：page 键缺省 1、显式空白/非法 → 0（offset 负 → DB 层异常）；
 * pageSize 键缺省 20、显式空白/非法/≤0 → **0 = 不分页返回全量**。
 * 只读（readOnly 事务），无副作用；无业务失败分支。
 */
@Schema(name = "MembersFrontInvoiceListSuccessEnvelope")
public class MembersFrontInvoiceListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（恒 2 键）")
	public MembersFrontInvoiceListDataDoc data;

	@Schema(name = "MembersFrontInvoiceListData")
	public static class MembersFrontInvoiceListDataDoc {

		@Schema(description = "发票总数（company_id+user_id 全量计数）", example = "1")
		public Long total_count;

		@Schema(description = "发票行数组（is_def 倒序+created 倒序；行 13 键见 MembersFrontInvoiceRow；无记录 []）")
		public List<MembersFrontInvoiceCreateSuccessEnvelopeDoc.MembersFrontInvoiceRowDoc> list;
	}
}
