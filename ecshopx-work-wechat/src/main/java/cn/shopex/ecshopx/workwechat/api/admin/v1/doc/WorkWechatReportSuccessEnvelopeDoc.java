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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取企业微信通讯录成功信封（标准 ApiResult）。
 * data=部门树数组（企微 department/list 行透传，按 id/parentid 组树；无部门 → []）。
 * 副作用：企微 access_token 获取 + department/list 只读查询；无本地写库。
 * @Activated(routeAlias="workwechat.report.info")；类级 DINGO/DINGO_422/unauthorized=true；GET 不触发类级 @ShopLog。
 */
@Schema(name = "WorkWechatReportSuccessEnvelope")
public class WorkWechatReportSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "部门树数组（节点键见 WorkWechatReportDeptNode；企微其余键透传）")
	public java.util.List<WorkWechatReportDeptNodeDoc> data;
}
