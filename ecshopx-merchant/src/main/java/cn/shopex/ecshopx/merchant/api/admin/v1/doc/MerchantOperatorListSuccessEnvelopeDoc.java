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
 * 仅 OpenAPI 文档；商户账号列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(body)}，
 * MerchantOperatorController.getOperatorList:150-157）。data 恒 3 键：total_count（long）/ list（行数组，见 MerchantOperatorListRow，6 键）/
 * datapass_block（回显，string 或 integer）。
 * 分页：page 必填正整数、pageSize 必填 1～50（别名 page_size）；params JSON 为**独立通道（不与扁平 query 合并）**；
 * m.created DESC；total=0 → list []。
 * 失败（HTTP 200 Dingo）：422 当前页数为大于0的整数 / 每页数量为1-50的整数 / 请求体须为JSON对象 / 请求体JSON格式错误；
 * 403 未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。
 * 副作用：datapass 审计——非豁免账号校验通过时 INSERT operator_data_pass_log；未通过置 request 属性
 * x-datapass-block=1（触发 mobile 脱敏）。其余只读。
 * @DataPass + @Activated(routeAlias="merchant.operator.list")。
 */
@Schema(name = "MerchantOperatorListSuccessEnvelope")
public class MerchantOperatorListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 3 键）")
	public MerchantOperatorListDataDoc data;

	/** data（恒 3 键）。证据：MerchantOperatorListQueryService.query:98-101 + MerchantOperatorController.getOperatorList:152。 */
	@Schema(name = "MerchantOperatorListData")
	public static class MerchantOperatorListDataDoc {

		@Schema(description = "总数（long；company + JWT 范围 + 筛选条件计数）", example = "100")
		public Long total_count;

		@Schema(description = "账号行数组（m.created DESC；每行恒 6 键；无数据 []）")
		public List<MerchantOperatorListRowDoc> list;

		@Schema(
				description =
						"datapass 屏蔽标记回显（string 或 integer）。优先级：query x-datapass-block（原样字符串）"
								+ " → request 属性（datapass 校验未通过时置整数 1）→ header X-Datapass-Block（trim 字符串）→ 缺省整数 0。"
								+ "非 0/非空即触发行内 mobile 脱敏",
				example = "0")
		public Object datapass_block;
	}
}