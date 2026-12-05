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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 渲染图详情成功信封（标准 ApiResult，front KuController.getDesignerPicById）。
 * 证据：{@code KujialeDesignerWorksDetailService.getDesignerPicByPicId}——
 * kujiale_designer_works_pic WHERE pic_id LIMIT 1（**无 company 过滤**）；
 * **查无（含 pic_id 未传）→ data=[]**；命中 → picToSnakeMap 12 键（复用 KujialeFrontWorksPic；
 * **pano_link 库值原样，不做域名替换**，区别方案详情端）。只读。
 */
@Schema(name = "KujialeFrontDesignerPicSuccessEnvelope")
public class KujialeFrontDesignerPicSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "双形态：渲染图行 12 键（KujialeFrontWorksPic）或 **[]**（查无/pic_id 未传）",
			oneOf = {KujialeFrontWorksPicDoc.class})
	public Object data;
}