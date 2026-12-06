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

package cn.shopex.ecshopx.kujiale.api.front.v1.doc;

import cn.shopex.ecshopx.kujiale.api.front.v1.doc.KujialeFrontWorksBasicInfoDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 方案浏览量成功信封（标准 ApiResult，front KuController.updateDesignViewCount）。
 * 证据：{@code KujialeDesignerWorksDetailService.updateViewCountReturningRow}（@Transactional）——
 * WHERE design_id+plan_id 查无 → Resource「未查询到更新数据」嵌入 422；
 * 命中 → view_count+1 UPDATE 后 worksToSnakeMap 返回（**view_count 为更新后值**，区别详情端返回更新前读值）。
 * data=24 键基础行；**本端点不做 pano 域名替换、无 design_mesh_url 派生键**（区别详情端 basicInfo 25 键）——
 * schema 复用 KujialeFrontWorksBasicInfo（25 键超集），design_mesh_url 本端点不出现（见该键说明）。
 */
@Schema(name = "KujialeFrontViewcountSuccessEnvelope")
public class KujialeFrontViewcountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后的方案基础行（24 键；无 design_mesh_url/pano 替换；view_count 已 +1）")
	public KujialeFrontWorksBasicInfoDoc data;
}