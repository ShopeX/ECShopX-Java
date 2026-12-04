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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长申请提交业务失败 data（message + status_code 422；HTTP 仍 200）。
 * 固定文案：不能重复申请（同租户+会员+店铺存在 approve_status≠2 行）/ 已经是团长，不能再申请 / 附加信息序列化失败 / 申请提交失败（INSERT 无 id）；
 * 动态文案：字段配置 alert_required_message（缺省 请填写该字段）/ alert_validate_message（缺省 格式不正确），按字段类型 text/number(range)/date/radio/checkbox/mobile/image 校验。
 */
@Schema(name = "CommunityApplySubmitBizFailData")
public class CommunityApplySubmitBizFailDataDoc {

	@Schema(description = "错误文案（固定或字段配置动态）", example = "不能重复申请")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
