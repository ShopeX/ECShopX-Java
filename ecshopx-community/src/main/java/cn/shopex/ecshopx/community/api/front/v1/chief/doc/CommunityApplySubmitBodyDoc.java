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
 * 仅 OpenAPI 文档；团长申请提交请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * distributor_id 宽松解析（null/非数字 → 0）；chief_name 可选（trim 落库）；chief_mobile 恒 JWT 解析手机号覆盖。
 * **动态自定义字段**：apply_fields 配置的 key_name 作为请求键（is_default≠0 的默认字段除外）；lazy 校验——仅校验请求中出现且 is_open/is_edit 开启的字段；
 * 必填缺失 → 422 alert_required_message（缺省「请填写该字段」）；格式错 → 422 alert_validate_message（缺省「格式不正确」）；radio 值先按 value/label/key/下标归一。
 * 固定可证键：distributor_id/chief_name；动态键证据：ConfigRequestFieldsApplicationService.listAllChiefApplyFieldsHandled + buildExtraDataNested（key_name → {label,value,type}）。
 */
@Schema(name = "CommunityApplySubmitBody")
public class CommunityApplySubmitBodyDoc {

	@Schema(description = "店铺 id（宽松解析：null/非数字 → 0=平台）", example = "0")
	public Object distributor_id;

	@Schema(description = "团长名（可选；trim 落库；缺失 → null）", example = "张三")
	public Object chief_name;

	@Schema(description = "自定义字段示例（**动态键=apply_fields 配置 key_name**；本例 wechat_no 为示意，实际以配置为准；值经 lazy 校验后进入 extra_data）", example = "wx_zhangsan")
	public Object wechat_no;
}
