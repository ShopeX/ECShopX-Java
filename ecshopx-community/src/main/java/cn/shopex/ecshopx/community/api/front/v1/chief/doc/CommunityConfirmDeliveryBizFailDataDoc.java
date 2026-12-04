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
 * 仅 OpenAPI 文档；确认收货失败 data（message + status_code 422；DINGO_422）。
 * 文案：活动ID无效（path 非正整数）/ 无效的活动（不存在/他租户）/ 没有当前活动的操作权限（chief_id 不匹配，**本端点为 Resource 422 非 Forbidden 403**）/ 未成团的活动不能确认收货（activity_status≠success）/ 未发货的活动不能确认收货（delivery_status≠DONE）/ 未查询到更新数据（UPDATE 0 行或重查 null）。
 */
@Schema(name = "CommunityConfirmDeliveryBizFailData")
public class CommunityConfirmDeliveryBizFailDataDoc {

	@Schema(description = "错误文案（六种固定）", example = "未成团的活动不能确认收货")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
