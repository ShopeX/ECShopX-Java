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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；编辑POS账号业务失败信封（HTTP 仍 200）。
 * 证据：{@code PosStoreAccountWriteService.update}（:117-155）+
 * {@code PosStoreAccountRules}（:38-149）+ {@code PosStoreAccountScope}：
 * BadRequest/ResourceException 缺省 422；ForbiddenException（无访问权限）经
 * handleForbidden + @DingoResponse → HTTP 200 data.status_code=403。
 */
@Schema(
		name = "CompanysPosAccountUpdateBizFailEnvelope",
		description = "编辑POS账号业务失败（HTTP 200，data.status_code=422/403）")
public class CompanysPosAccountUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysPosAccountUpdateBizFailDataDoc data;

	@Schema(name = "CompanysPosAccountUpdateBizFailData")
	public static class CompanysPosAccountUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：缺少企业或账号信息 / 无访问权限 / 数据已变更，请刷新后重试 / 状态无效 /"
								+ " 离职账号不可恢复 / 请选择调入门店 / 请选择新角色 / 姓名不能超过30个字符 /"
								+ " 姓名仅支持中文、英文字母和数字 / 邮箱格式不正确 / 手机号格式不正确",
				example = "数据已变更，请刷新后重试")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：422 校验/乐观锁/业务失败 /"
						+ " 403 账号不存在・跨公司・门店越权（无访问权限）",
				example = "422")
		public Integer status_code;
	}
}