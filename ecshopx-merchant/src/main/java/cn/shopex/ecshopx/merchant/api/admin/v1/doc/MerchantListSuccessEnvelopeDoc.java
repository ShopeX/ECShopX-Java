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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商户列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * MerchantController.getList:238-245）。data 恒 3 键：total_count（long）/ list（行数组，见 MerchantListRow，27 属性）/
 * datapass_block（回显，string 或 integer）。
 * 证据：MerchantListQueryService.query:91-94（total_count/list）+ 控制器追加 datapass_block。
 * 分页：page/pageSize 必填（pageSize 1～1000，别名 page_size）；created DESC；total=0 → list []。
 * 失败（HTTP 200 Dingo）：422 分页/time_start/params 校验文案；403 未激活 / 未激活或者被禁止登入 /
 * 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。
 * 副作用：datapass 审计——非豁免账号校验通过时 INSERT operator_data_pass_log；未通过置 request 属性
 * x-datapass-block=1（触发 contact_name/contact_mobile 脱敏）。其余只读。
 * @DataPass + @Activated(routeAlias="merchant.list")。
 */
@Schema(name = "MerchantListSuccessEnvelope")
public class MerchantListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public MerchantListDataDoc data;

	/** data（恒 3 键）。证据：MerchantListQueryService.query:91-94 + MerchantController.getList:240。 */
	@Schema(name = "MerchantListData")
	public static class MerchantListDataDoc {

		@Schema(description = "总数（long；company_id + 筛选条件计数）", example = "100")
		public Long total_count;

		@Schema(description = "商户行数组（created DESC；每行 26 固定 + 1 条件键；无数据 []）")
		public List<MerchantListRowDoc> list;

		@Schema(
				description =
						"datapass 屏蔽标记回显（string 或 integer）。优先级：query x-datapass-block（原样字符串）"
								+ " → request 属性（datapass 校验未通过时置整数 1）→ header X-Datapass-Block（trim 字符串）→ 缺省整数 0。"
								+ "非 0/非空即触发行内 contact_name/contact_mobile 脱敏",
				example = "0")
		public Object datapass_block;
	}
}